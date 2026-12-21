package org.curso.ecommerce.projeto_nexo.pedido.application.controller;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.curso.ecommerce.projeto_nexo.pedido.application.dto.PedidoRequestDTO;
import org.curso.ecommerce.projeto_nexo.pedido.application.dto.PedidoResponseDTO;
import org.curso.ecommerce.projeto_nexo.pedido.application.service.PedidoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/pedidos")
@AllArgsConstructor
public class PedidoController {

    private final PedidoService service;

    @PostMapping
    public ResponseEntity<PedidoResponseDTO> criar(@Valid @RequestBody PedidoRequestDTO dto){
        PedidoResponseDTO response = service.criar(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<PedidoResponseDTO>> listarTodos(){
        return ResponseEntity.ok(service.listarTodos());
    }
}
