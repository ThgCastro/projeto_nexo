package org.curso.ecommerce.projeto_nexo.usuario.infrastructure.repository;

import org.curso.ecommerce.projeto_nexo.usuario.infrastructure.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    boolean existsByEmail(String email);
    Optional<Usuario> findByClerkId(String clerkId);
}
