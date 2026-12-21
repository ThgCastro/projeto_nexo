package org.curso.ecommerce.projeto_nexo.pedido.application.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ItemPedidoRequestDTO(
        @NotNull(message = "Id é obrigatório") Long produtoId,
        @Positive(message = "A quantidade deve ser maior que zero") int quantidade
) {
}
