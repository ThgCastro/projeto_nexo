package org.curso.ecommerce.projeto_nexo.categoria.application.dto;

import org.curso.ecommerce.projeto_nexo.categoria.infrastructure.entity.Categoria;

public record CategoriaResponseDTO (Long id, String nome, String slug) {

    public static CategoriaResponseDTO fromEntity(Categoria categoria){
        return new CategoriaResponseDTO(categoria.getId(), categoria.getNome(), categoria.getSlug());
    }
}
