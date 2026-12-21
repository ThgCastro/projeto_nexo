package org.curso.ecommerce.projeto_nexo.produto.application.service;

import lombok.RequiredArgsConstructor;
import org.curso.ecommerce.projeto_nexo.categoria.infrastructure.entity.Categoria;
import org.curso.ecommerce.projeto_nexo.categoria.infrastructure.repository.CategoriaRepository;
import org.curso.ecommerce.projeto_nexo.config.exception.ResourceNotFoundException;
import org.curso.ecommerce.projeto_nexo.produto.application.dto.ProdutoRequestDTO;
import org.curso.ecommerce.projeto_nexo.produto.application.dto.ProdutoResponseDTO;
import org.curso.ecommerce.projeto_nexo.produto.infrastructure.entity.Produto;
import org.curso.ecommerce.projeto_nexo.produto.infrastructure.repository.ProdutoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProdutoService {

    public final ProdutoRepository produtoRepository;
    public final CategoriaRepository categoriaRepository;

    @Transactional
    public ProdutoResponseDTO criar(ProdutoRequestDTO requestDTO){
        if (produtoRepository.existsBySlug(requestDTO.slug())){
            throw new IllegalArgumentException("Já existe um produto com esse slug");
        }
        Categoria categoria = categoriaRepository.findById(requestDTO.categoriaId())
                .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada"));

        Produto produto = new Produto();
        produto.setNome(requestDTO.nome());
        produto.setDescricao(requestDTO.descricao());
        produto.setPrecoCent(requestDTO.precoCent());
        produto.setQtdeEstoque(requestDTO.qtdeEstoque());
        produto.setImagemUrl(requestDTO.imageUrl());
        produto.setSlug(requestDTO.slug());
        produto.setAtivo(true);
        produto.setCategoria(categoria);

        Produto salvo = produtoRepository.save(produto);
        return ProdutoResponseDTO.fromEntity(salvo);
    }

    @Transactional(readOnly = true)
    public List<ProdutoResponseDTO> listarTodos(){
        return produtoRepository.findAll()
                .stream()
                .map(ProdutoResponseDTO::fromEntity)
                .toList();
    }
}
