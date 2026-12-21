package org.curso.ecommerce.projeto_nexo.usuario.application.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.curso.ecommerce.projeto_nexo.usuario.application.dto.UsuarioRequestDTO;
import org.curso.ecommerce.projeto_nexo.usuario.application.dto.UsuarioResponseDTO;
import org.curso.ecommerce.projeto_nexo.usuario.application.service.UsuarioService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService service;

    @PostMapping
    public ResponseEntity<UsuarioResponseDTO> criar(@Valid @RequestBody UsuarioRequestDTO dto){
        UsuarioResponseDTO response = service.criar(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<UsuarioResponseDTO>> listarTodos(){
        return ResponseEntity.ok(service.listarTodos());
    }
}
