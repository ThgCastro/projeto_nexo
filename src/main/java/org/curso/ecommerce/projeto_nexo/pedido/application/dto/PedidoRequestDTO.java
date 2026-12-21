package org.curso.ecommerce.projeto_nexo.pedido.application.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record PedidoRequestDTO(
        @NotNull(message = "Usuário é obrigatório") Long usuarioId,
        @NotEmpty(message = "O pedido deve ter pelo menos um item")
        @Valid List<ItemPedidoRequestDTO> itens
) {
}
