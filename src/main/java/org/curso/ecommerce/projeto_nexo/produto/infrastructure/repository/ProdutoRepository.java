package org.curso.ecommerce.projeto_nexo.produto.infrastructure.repository;

import org.curso.ecommerce.projeto_nexo.produto.infrastructure.entity.Produto;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {
    boolean existsBySlug(String slug);
}
