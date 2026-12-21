package org.curso.ecommerce.projeto_nexo.pagamento.controller;

import lombok.RequiredArgsConstructor;
import org.curso.ecommerce.projeto_nexo.pagamento.dto.CheckoutResponseDTO;
import org.curso.ecommerce.projeto_nexo.pagamento.service.PagamentoService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.nio.file.AccessDeniedException;

@RestController
@RequestMapping("/pagamentos")
@RequiredArgsConstructor
public class PagamentoController {

    private final PagamentoService pagamentoService;

    @PostMapping("/checkout/{pedidoId}")
    public ResponseEntity<CheckoutResponseDTO> criarCheckout(@PathVariable Long pedidoId,
                                                             @AuthenticationPrincipal Jwt jwt) throws AccessDeniedException {
        return ResponseEntity.ok(pagamentoService.criarSessaoCheckout(pedidoId, jwt.getSubject()));
    }

    @PostMapping("/webhook")
    public ResponseEntity<String> webhook(@RequestBody String payload,
                                          @RequestHeader("Stripe-Signature") String sigHeader){
        pagamentoService.processarWebhook(payload, sigHeader);
        return ResponseEntity.ok("Webhook processado com sucesso");
    }
}
