package org.curso.ecommerce.projeto_nexo.pagamento.controller;

import lombok.RequiredArgsConstructor;
import org.curso.ecommerce.projeto_nexo.pagamento.dto.CheckoutResponseDTO;
import org.curso.ecommerce.projeto_nexo.pagamento.service.PagamentoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/pagamentos")
@RequiredArgsConstructor
public class PagamentoController {

    private final PagamentoService pagamentoService;

    @PostMapping("/checkout/{pedidoId}")
    public ResponseEntity<CheckoutResponseDTO> criarCheckout(@PathVariable Long pedidoId){
        return ResponseEntity.ok(pagamentoService.criarSessaoCheckout(pedidoId));
    }

    @PostMapping("/webhook")
    public ResponseEntity<String> webhook(@RequestBody String payload,
                                          @RequestHeader("Stripe-Signature") String sigHeader){
        pagamentoService.processarWebhook(payload, sigHeader);
        return ResponseEntity.ok("Webhook processado com sucesso");
    }
}
