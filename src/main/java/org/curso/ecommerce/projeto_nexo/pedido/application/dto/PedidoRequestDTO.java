package org.curso.ecommerce.projeto_nexo.pedido.application.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record PedidoRequestDTO(
        @NotEmpty(message = "O pedido deve ter pelo menos um item")
        @Valid List<ItemPedidoRequestDTO> itens
) {
}
