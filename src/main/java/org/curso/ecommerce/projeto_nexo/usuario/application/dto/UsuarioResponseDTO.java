package org.curso.ecommerce.projeto_nexo.usuario.application.dto;

import org.curso.ecommerce.projeto_nexo.usuario.infrastructure.entity.Role;
import org.curso.ecommerce.projeto_nexo.usuario.infrastructure.entity.Usuario;

import java.time.Instant;

public record UsuarioResponseDTO(
        Long id,
        String clerkId,
        String nome,
        String email,
        Role role,
        Instant dataCriacao
) {
    public static UsuarioResponseDTO fromEntity(Usuario usuario){
        return new UsuarioResponseDTO(
                usuario.getId(),
                usuario.getClerkId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getRole(),
                usuario.getDataCriacao()
        );
    }
}
