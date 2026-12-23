package org.curso.ecommerce.projeto_nexo.pedido.application.controller;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.curso.ecommerce.projeto_nexo.pedido.application.dto.PedidoRequestDTO;
import org.curso.ecommerce.projeto_nexo.pedido.application.dto.PedidoResponseDTO;
import org.curso.ecommerce.projeto_nexo.pedido.application.service.PedidoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/pedidos")
@AllArgsConstructor
public class PedidoController {

    private final PedidoService service;

    @PostMapping
    public ResponseEntity<PedidoResponseDTO> criar(@RequestBody @Valid PedidoRequestDTO dto,
                                                   @AuthenticationPrincipal Jwt jwt){
        String clerkId = jwt.getSubject();
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criar(dto, clerkId));
    }

    @GetMapping
    public ResponseEntity<List<PedidoResponseDTO>> listarMeusPedidos(@AuthenticationPrincipal Jwt jwt){
        String clerkId = jwt.getSubject();
        return ResponseEntity.ok(service.listar(clerkId));
    }
}
