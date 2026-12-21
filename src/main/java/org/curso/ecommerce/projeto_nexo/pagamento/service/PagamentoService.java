package org.curso.ecommerce.projeto_nexo.pagamento.service;

import com.stripe.exception.SignatureVerificationException;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.model.EventDataObjectDeserializer;
import com.stripe.net.Webhook;
import com.stripe.param.checkout.SessionCreateParams;
import lombok.RequiredArgsConstructor;
import org.curso.ecommerce.projeto_nexo.config.exception.ResourceNotFoundException;
import org.curso.ecommerce.projeto_nexo.notificacao.service.NotificacaoService;
import org.curso.ecommerce.projeto_nexo.pagamento.dto.CheckoutResponseDTO;
import org.curso.ecommerce.projeto_nexo.pedido.infrastructure.entity.ItemPedido;
import org.curso.ecommerce.projeto_nexo.pedido.infrastructure.entity.Pedido;
import org.curso.ecommerce.projeto_nexo.pedido.infrastructure.entity.StatusPedido;
import org.curso.ecommerce.projeto_nexo.pedido.infrastructure.repository.PedidoRepository;
import com.stripe.model.checkout.Session;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.AccessDeniedException;

@Service
@RequiredArgsConstructor
public class PagamentoService {

    public final PedidoRepository pedidoRepository;
    private final NotificacaoService notificacaoService;

    @Value("${stripe.webhook.secret}")
    private String webhookSecret;

    @Transactional
    public void processarWebhook(String payload, String sigHeader){
        Event event;
        try {
            event = Webhook.constructEvent(payload, sigHeader, webhookSecret);
        } catch (SignatureVerificationException e) {
            throw new IllegalArgumentException("Assinatura do webhook inválida");
        }
        if ("checkout.session.completed".equals(event.getType())){
            EventDataObjectDeserializer deserializer = event.getDataObjectDeserializer();
            if (deserializer.getObject().isPresent() && deserializer.getObject().get() instanceof Session session){
                Pedido pedido = pedidoRepository.findByStripeSessionId(session.getId())
                        .orElseThrow(() -> new ResourceNotFoundException("Pedido não encontrado"));
                if (pedido.getStatusPedido() == StatusPedido.PAGO){
                    return;
                }
                pedido.setStatusPedido(StatusPedido.PAGO);
                pedidoRepository.save(pedido);
                notificacaoService.enviarConfirmacaoPagamento(pedido);
            }
        }
    }

    @Transactional
    public CheckoutResponseDTO criarSessaoCheckout(Long pedidoId, String clerkId) throws AccessDeniedException {
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido não encontrado"));
        if(!pedido.getUsuario().getClerkId().equals(clerkId)){
            throw new AccessDeniedException("Você não tem permissão para pagar esse pedido");
        }
        if (pedido.getStatusPedido() != StatusPedido.PENDENTE){
            throw new IllegalArgumentException("Apenas pedidos pendentes podem ir ao checkout");
        }
        SessionCreateParams.Builder paramsBuilder = SessionCreateParams.builder()
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .setSuccessUrl("http://localhost:3000/sucesso?session_id={CHECKOUT_SESSION_ID}")
                .setCancelUrl("http://localhost:3000/cancelado");
        for (ItemPedido item : pedido.getItens()){
            SessionCreateParams.LineItem lineItem = SessionCreateParams.LineItem.builder()
                    .setQuantity((long) item.getQuantidade())
                    .setPriceData(
                            SessionCreateParams.LineItem.PriceData.builder()
                                    .setCurrency("brl")
                                    .setUnitAmount((long) item.getPrecoUnitarioCents())
                                    .setProductData(
                                            SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                                    .setName(item.getProduto().getNome())
                                                    .build()
                                    )
                                    .build()
                    )
                    .build();
            paramsBuilder.addLineItem(lineItem);
        }
        try{
            Session session = Session.create(paramsBuilder.build());
            pedido.setStripeSessionId(session.getId());
            pedidoRepository.save(pedido);
            return new CheckoutResponseDTO(session.getId(), session.getUrl());
        } catch (StripeException e) {
            throw new RuntimeException("Erro ao criar sessão no Stripe: " + e.getMessage());
        }
    }
}
