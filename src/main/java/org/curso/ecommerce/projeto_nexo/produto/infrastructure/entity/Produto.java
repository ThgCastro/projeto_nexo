package org.curso.ecommerce.projeto_nexo.produto.infrastructure.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.curso.ecommerce.projeto_nexo.categoria.infrastructure.entity.Categoria;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "produto")
public class Produto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "nome", nullable = false)
    private String nome;
    @Column(name = "descricao", columnDefinition = "TEXT")
    private String descricao;
    @Column(name = "preco", nullable = false)
    private int precoCent;
    @Column(name = "estoque", nullable = false)
    private int qtdeEstoque;
    @Column(name = "imagem")
    private String imagemUrl;
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant dataCriacao;
    @Column(name = "ativo", nullable = false)
    private boolean ativo;
    @Column(unique = true)
    private String slug;

    @ManyToOne
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

}
