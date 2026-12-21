package org.curso.ecommerce.projeto_nexo.categoria.infrastructure.repository;

import org.curso.ecommerce.projeto_nexo.categoria.infrastructure.entity.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
    boolean existsBySlug(String slug);
}
