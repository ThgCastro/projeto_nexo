package org.curso.ecommerce.projeto_nexo.categoria.application.service;

import lombok.RequiredArgsConstructor;
import org.curso.ecommerce.projeto_nexo.categoria.application.dto.CategoriaRequestDTO;
import org.curso.ecommerce.projeto_nexo.categoria.application.dto.CategoriaResponseDTO;
import org.curso.ecommerce.projeto_nexo.categoria.infrastructure.entity.Categoria;
import org.curso.ecommerce.projeto_nexo.categoria.infrastructure.repository.CategoriaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoriaService {

    private final CategoriaRepository repository;

    public CategoriaResponseDTO criar(CategoriaRequestDTO requestDTO){
        if (repository.existsBySlug(requestDTO.slug())){
            throw new IllegalArgumentException("Categoria já existente pelo slug informado");
        }
        Categoria categoria = new Categoria();
        categoria.setNome(requestDTO.nome());
        categoria.setSlug(requestDTO.slug());
        Categoria salva = repository.save(categoria);
        return CategoriaResponseDTO.fromEntity(salva);
    }

    @Transactional(readOnly = true)
    public List<CategoriaResponseDTO> listarTodasCategorias(){
        return repository.findAll()
                .stream()
                .map(CategoriaResponseDTO::fromEntity)
                .toList();
    }
}
