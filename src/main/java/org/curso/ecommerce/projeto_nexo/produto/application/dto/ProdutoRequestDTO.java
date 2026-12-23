package org.curso.ecommerce.projeto_nexo.produto.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public record ProdutoRequestDTO(@NotBlank(message = "O nome é obrigatório") String nome,
                                String descricao,
                                @Positive(message = "O preço deve ser maior de zero") int precoCent,
                                @PositiveOrZero(message = "O estoque não pode ser negativo") int qtdeEstoque,
                                String imageUrl,
                                @NotBlank(message = "O slug é obrigatório") String slug,
                                @NotNull(message = "A categoria é obrigatória") Long categoriaId) {
}
