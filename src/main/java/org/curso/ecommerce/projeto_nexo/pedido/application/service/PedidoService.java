package org.curso.ecommerce.projeto_nexo.pedido.application.service;

import lombok.RequiredArgsConstructor;
import org.curso.ecommerce.projeto_nexo.config.exception.ResourceNotFoundException;
import org.curso.ecommerce.projeto_nexo.pedido.application.dto.ItemPedidoRequestDTO;
import org.curso.ecommerce.projeto_nexo.pedido.application.dto.PedidoRequestDTO;
import org.curso.ecommerce.projeto_nexo.pedido.application.dto.PedidoResponseDTO;
import org.curso.ecommerce.projeto_nexo.pedido.infrastructure.entity.ItemPedido;
import org.curso.ecommerce.projeto_nexo.pedido.infrastructure.entity.Pedido;
import org.curso.ecommerce.projeto_nexo.pedido.infrastructure.entity.StatusPedido;
import org.curso.ecommerce.projeto_nexo.pedido.infrastructure.repository.PedidoRepository;
import org.curso.ecommerce.projeto_nexo.produto.infrastructure.entity.Produto;
import org.curso.ecommerce.projeto_nexo.produto.infrastructure.repository.ProdutoRepository;
import org.curso.ecommerce.projeto_nexo.usuario.infrastructure.entity.Usuario;
import org.curso.ecommerce.projeto_nexo.usuario.infrastructure.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final UsuarioRepository usuarioRepository;
    private final ProdutoRepository produtoRepository;

    @Transactional
    public PedidoResponseDTO criar(PedidoRequestDTO dto, String clerkId){
        Usuario usuario = usuarioRepository.findByClerkId(clerkId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado"));
        Pedido pedido = new Pedido();
        pedido.setUsuario(usuario);
        pedido.setStatusPedido(StatusPedido.PENDENTE);
        pedido.setStripeSessionId("temp_" + UUID.randomUUID());

        int totalCents = 0;

        for (ItemPedidoRequestDTO itemDto : dto.itens()){
            Produto produto = produtoRepository.findByIdForUpdate(itemDto.produtoId())
                    .orElseThrow(() -> new ResourceNotFoundException("Produto não encontrado"));
            if (!produto.isAtivo()){
                throw new IllegalArgumentException("Produto indisponível" + produto.getNome());
            }
            if (produto.getQtdeEstoque() < itemDto.quantidade()){
                throw new IllegalArgumentException("Estoque insuficiente para o produto: " + produto.getNome());
            }
            produto.setQtdeEstoque(produto.getQtdeEstoque() - itemDto.quantidade());

            ItemPedido item = new ItemPedido();
            item.setPedido(pedido);
            item.setProduto(produto);
            item.setQuantidade(itemDto.quantidade());
            item.setPrecoUnitarioCents(produto.getPrecoCent());

            pedido.getItens().add(item);
            totalCents += produto.getPrecoCent() * itemDto.quantidade();
        }
        pedido.setTotal(totalCents);
        Pedido salvo = pedidoRepository.save(pedido);
        return PedidoResponseDTO.fromEntity(salvo);
    }

    @Transactional
    public List<PedidoResponseDTO> listar(String clerkId){
        return pedidoRepository.findByUsuarioClerkId(clerkId)
                .stream()
                .map(PedidoResponseDTO::fromEntity)
                .toList();
    }

}
