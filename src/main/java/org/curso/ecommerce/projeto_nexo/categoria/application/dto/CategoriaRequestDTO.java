package org.curso.ecommerce.projeto_nexo.categoria.application.dto;

import jakarta.validation.constraints.NotBlank;

public record CategoriaRequestDTO(
        @NotBlank(message = "O nome é obrigatório") String nome,
        @NotBlank(message = "O slug é obrigatório") String slug
) {
}
