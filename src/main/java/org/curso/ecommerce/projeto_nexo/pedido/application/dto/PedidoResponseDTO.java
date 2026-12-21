package org.curso.ecommerce.projeto_nexo.pedido.application.dto;

import org.curso.ecommerce.projeto_nexo.pedido.infrastructure.entity.Pedido;
import org.curso.ecommerce.projeto_nexo.pedido.infrastructure.entity.StatusPedido;

import java.time.Instant;
import java.util.List;

public record PedidoResponseDTO(
        Long id,
        Long usuarioId,
        StatusPedido statusPedido,
        int totalCents,
        String stripeSessionId,
        Instant dataCriacao,
        List<ItemPedidoResponseDTO> itens
) {
    public static PedidoResponseDTO fromEntity(Pedido pedido){
        List<ItemPedidoResponseDTO> itensDto = pedido.getItens()
                .stream()
                .map(ItemPedidoResponseDTO::fromEntity)
                .toList();
        return new PedidoResponseDTO(
                pedido.getId(),
                pedido.getUsuario().getId(),
                pedido.getStatusPedido(),
                pedido.getTotal(),
                pedido.getStripeSessionId(),
                pedido.getDataCriacao(),
                itensDto
        );
    }
}
