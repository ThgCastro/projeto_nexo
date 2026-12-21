package org.curso.ecommerce.projeto_nexo.pedido.application.dto;

import org.curso.ecommerce.projeto_nexo.pedido.infrastructure.entity.ItemPedido;

public record ItemPedidoResponseDTO(
        Long produtoId,
        String produtoNome,
        int quantidade,
        int precoUnitarioCents
) {
    public static ItemPedidoResponseDTO fromEntity(ItemPedido item){
        return new ItemPedidoResponseDTO(
                item.getProduto().getId(),
                item.getProduto().getNome(),
                item.getQuantidade(),
                item.getPrecoUnitarioCents()
        );
    }
}
