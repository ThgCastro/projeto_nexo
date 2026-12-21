package org.curso.ecommerce.projeto_nexo.produto.application.dto;

import org.curso.ecommerce.projeto_nexo.produto.infrastructure.entity.Produto;

public record ProdutoResponseDTO(
        Long id,
        String nome,
        String descricao,
        int precoCent,
        int qtdeEstoque,
        String imagemUrl,
        boolean ativo,
        String slug,
        Long categoriaId,
        String categoriaNome
) {
    public static ProdutoResponseDTO fromEntity(Produto produto){
        return new ProdutoResponseDTO(
                produto.getId(),
                produto.getNome(),
                produto.getDescricao(),
                produto.getPrecoCent(),
                produto.getQtdeEstoque(),
                produto.getImagemUrl(),
                produto.isAtivo(),
                produto.getSlug(),
                produto.getCategoria().getId(),
                produto.getCategoria().getNome()
        );
    }
}
