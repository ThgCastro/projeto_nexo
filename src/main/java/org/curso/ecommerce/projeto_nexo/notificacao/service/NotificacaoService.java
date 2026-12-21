package org.curso.ecommerce.projeto_nexo.notificacao.service;

import lombok.extern.slf4j.Slf4j;
import org.curso.ecommerce.projeto_nexo.pedido.infrastructure.entity.Pedido;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class NotificacaoService {

    private final RestClient restClient;
    private final String fromEmail;

    public NotificacaoService(@Value("${resend.api.key}") String apiKey,
                              @Value("${resend.from.email}") String fromEmail){
        this.fromEmail = fromEmail;
        this.restClient = RestClient.builder()
                .baseUrl("https://api.resend.com")
                .defaultHeader("Authorization", "Bearer " + apiKey)
                .build();
    }

    public void enviarConfirmacaoPagamento(Pedido pedido){
        String emailDestino = pedido.getUsuario().getEmail();
        String valorFormatado = String.format("R$ %.2f", pedido.getTotal() / 100.0);

        String html = """
                <h2>Pagamento confirmado</h2>
                <p>Olá, %s</p>
                <p>Recebemos a confirmação do pagamento do seu pedido <strong>#%d</strong>.</p>
                <p><strong>Valor total: </strong>%s</p>
                <p>Obrigado por comprar na Nexo!</p>
                """.formatted(pedido.getUsuario().getNome(), pedido.getId(), valorFormatado);
        Map<String, Object> body = Map.of(
                "from", fromEmail,
                "to", List.of(emailDestino),
                "subject", "confirmação de pagamento - Pedido #" + pedido.getId(),
                "html", html
        );
        try {
            restClient.post()
                    .uri("/emails")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .toBodilessEntity();
            log.info("Email de confirmação enviado para {} (Pedido #{})", emailDestino, pedido.getId());
        } catch (Exception e) {
            log.error("Falha ao enviar e-mail do Pedido #{}: {}", pedido.getId(), e.getMessage());
        }
    }
}
