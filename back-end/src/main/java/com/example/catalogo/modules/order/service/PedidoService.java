package com.example.catalogo.modules.order.service;

import com.example.catalogo.modules.account.model.Usuario;
import com.example.catalogo.modules.cart.model.Carrinho;
import com.example.catalogo.modules.cart.model.ItemCarrinho;
import com.example.catalogo.modules.cart.repository.CarrinhoRepository;
import com.example.catalogo.modules.catalog.model.Perfume;
import com.example.catalogo.modules.catalog.repository.PerfumeRepository;
import com.example.catalogo.modules.order.dto.CriarPedidoDTO;
import com.example.catalogo.modules.order.dto.PedidoResponseDTO;
import com.example.catalogo.modules.order.model.*;
import com.example.catalogo.modules.order.repository.PedidoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final CarrinhoRepository carrinhoRepository;
    private final PerfumeRepository perfumeRepository;

    public PedidoService(
            PedidoRepository pedidoRepository,
            CarrinhoRepository carrinhoRepository,
            PerfumeRepository perfumeRepository) {
        this.pedidoRepository = pedidoRepository;
        this.carrinhoRepository = carrinhoRepository;
        this.perfumeRepository = perfumeRepository;
    }

    @Transactional
    public PedidoResponseDTO finalizarPedido(Usuario usuario, CriarPedidoDTO dto) {
        Carrinho carrinho = carrinhoRepository.findByUsuarioId(usuario.getId())
                .orElseThrow(() -> new IllegalStateException("Seu carrinho está vazio."));

        if (carrinho.getItens().isEmpty()) {
            throw new IllegalStateException("Adicione ao menos um item ao carrinho antes de finalizar o pedido.");
        }

        Pedido pedido = new Pedido();
        pedido.setUsuario(usuario);
        pedido.setFormaPagamento(dto.formaPagamento());
        pedido.setEnderecoEntrega(dto.enderecoEntrega());
        pedido.setObservacao(dto.observacao());
        pedido.setStatus(StatusPedido.PENDENTE);

        boolean aplicarDescontoAvista = dto.formaPagamento() == FormaPagamento.PIX;

        BigDecimal subtotalBruto = BigDecimal.ZERO;
        BigDecimal valorTotal = BigDecimal.ZERO;

        for (ItemCarrinho itemCarrinho : carrinho.getItens()) {
            Perfume perfume = perfumeRepository.findById(itemCarrinho.getPerfume().getId())
                    .orElseThrow(() -> new IllegalArgumentException("Perfume não encontrado no catálogo."));

            if (!perfume.isAtivo()) {
                throw new IllegalStateException("O perfume '" + perfume.getNome() + "' não está mais disponível.");
            }

            if (itemCarrinho.getQuantidade() > perfume.getEstoque()) {
                throw new IllegalStateException(
                        "Estoque insuficiente para '" + perfume.getNome() +
                                "'. Disponível: " + perfume.getEstoque() + " unidade(s)."
                );
            }

            // Baixa de estoque
            perfume.setEstoque(perfume.getEstoque() - itemCarrinho.getQuantidade());
            perfumeRepository.save(perfume);

            BigDecimal qtd = BigDecimal.valueOf(itemCarrinho.getQuantidade());
            BigDecimal precoUnitarioAplicado = aplicarDescontoAvista
                    ? perfume.getPrecoComDesconto()
                    : perfume.getPreco();

            BigDecimal subtotalItem = precoUnitarioAplicado.multiply(qtd);

            subtotalBruto = subtotalBruto.add(perfume.getPreco().multiply(qtd));
            valorTotal = valorTotal.add(subtotalItem);

            ItemPedido itemPedido = new ItemPedido();
            itemPedido.setPedido(pedido);
            itemPedido.setPerfume(perfume);
            itemPedido.setNomePerfume(perfume.getNome());
            itemPedido.setMarcaPerfume(perfume.getMarca());
            itemPedido.setPrecoUnitario(precoUnitarioAplicado);
            itemPedido.setQuantidade(itemCarrinho.getQuantidade());
            itemPedido.setSubtotal(subtotalItem);

            pedido.getItens().add(itemPedido);
        }

        pedido.setSubtotal(subtotalBruto);
        pedido.setDesconto(subtotalBruto.subtract(valorTotal));
        pedido.setValorTotal(valorTotal);

        Pedido pedidoSalvo = pedidoRepository.save(pedido);

        // Limpa o carrinho do usuário após concluir o pedido
        carrinho.getItens().clear();
        carrinho.atualizarTimestamp();
        carrinhoRepository.save(carrinho);

        return PedidoResponseDTO.fromEntity(pedidoSalvo);
    }

    @Transactional(readOnly = true)
    public List<PedidoResponseDTO> listarMeusPedidos(Usuario usuario) {
        return pedidoRepository.findByUsuarioIdOrderByCriadoEmDesc(usuario.getId())
                .stream()
                .map(PedidoResponseDTO::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public PedidoResponseDTO buscarPorId(Usuario usuario, UUID pedidoId) {
        Pedido pedido = pedidoRepository.findByIdAndUsuarioId(pedidoId, usuario.getId())
                .orElseThrow(() -> new IllegalArgumentException("Pedido não encontrado."));
        return PedidoResponseDTO.fromEntity(pedido);
    }

    @Transactional
    public PedidoResponseDTO cancelarMeuPedido(Usuario usuario, UUID pedidoId) {
        Pedido pedido = pedidoRepository.findByIdAndUsuarioId(pedidoId, usuario.getId())
                .orElseThrow(() -> new IllegalArgumentException("Pedido não encontrado."));

        if (pedido.getStatus() != StatusPedido.PENDENTE) {
            throw new IllegalStateException("Apenas pedidos com status PENDENTE podem ser cancelados.");
        }

        devolverEstoque(pedido);
        pedido.setStatus(StatusPedido.CANCELADO);

        return PedidoResponseDTO.fromEntity(pedidoRepository.save(pedido));
    }

    @Transactional
    public PedidoResponseDTO atualizarStatusAdmin(UUID pedidoId, StatusPedido novoStatus) {
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new IllegalArgumentException("Pedido não encontrado."));

        if (pedido.getStatus() == StatusPedido.CANCELADO) {
            throw new IllegalStateException("Não é possível alterar o status de um pedido já cancelado.");
        }

        if (novoStatus == StatusPedido.CANCELADO) {
            devolverEstoque(pedido);
        }

        pedido.setStatus(novoStatus);
        return PedidoResponseDTO.fromEntity(pedidoRepository.save(pedido));
    }

    private void devolverEstoque(Pedido pedido) {
        for (ItemPedido item : pedido.getItens()) {
            Perfume perfume = item.getPerfume();
            perfume.setEstoque(perfume.getEstoque() + item.getQuantidade());
            perfumeRepository.save(perfume);
        }
    }
}