package org.curso.ecommerce.projeto_nexo.pedido.infrastructure.repository;

import org.curso.ecommerce.projeto_nexo.pedido.infrastructure.entity.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    Optional<Pedido> findByStripeSessionId(String stripeSessionId);
    List<Pedido> findByUsuarioClerkId(String clerkId);
}
