package org.curso.ecommerce.projeto_nexo.pedido.infrastructure.repository;

import org.curso.ecommerce.projeto_nexo.pedido.infrastructure.entity.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
}
