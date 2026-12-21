package org.curso.ecommerce.projeto_nexo.produto.application.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.curso.ecommerce.projeto_nexo.produto.application.dto.ProdutoRequestDTO;
import org.curso.ecommerce.projeto_nexo.produto.application.dto.ProdutoResponseDTO;
import org.curso.ecommerce.projeto_nexo.produto.application.service.ProdutoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/produtos")
@RequiredArgsConstructor
public class ProdutoController {

    private final ProdutoService service;

    @PostMapping
    public ResponseEntity<ProdutoResponseDTO> criar(@Valid @RequestBody ProdutoRequestDTO dto){
        ProdutoResponseDTO response = service.criar(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<ProdutoResponseDTO>> listarTodos(){
        return ResponseEntity.ok(service.listarTodos());
    }
}
