package org.curso.ecommerce.projeto_nexo.categoria.application.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.curso.ecommerce.projeto_nexo.categoria.application.dto.CategoriaRequestDTO;
import org.curso.ecommerce.projeto_nexo.categoria.application.dto.CategoriaResponseDTO;
import org.curso.ecommerce.projeto_nexo.categoria.application.service.CategoriaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/categorias")
@RequiredArgsConstructor
public class CategoriaController {

    private final CategoriaService service;

    @PostMapping
    public ResponseEntity<CategoriaResponseDTO> criarCategoria(@Valid @RequestBody CategoriaRequestDTO dto){
        CategoriaResponseDTO response = service.criar(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<CategoriaResponseDTO>> listarTodas(){
        return ResponseEntity.ok(service.listarTodasCategorias());
    }
}
