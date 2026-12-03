package com.example.catalogo.modules.order.dto;

import com.example.catalogo.modules.order.model.FormaPagamento;
import com.example.catalogo.modules.order.model.Pedido;
import com.example.catalogo.modules.order.model.StatusPedido;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record PedidoResponseDTO(
        UUID id,
        StatusPedido status,
        FormaPagamento formaPagamento,
        BigDecimal subtotal,
        BigDecimal desconto,
        BigDecimal valorTotal,
        String enderecoEntrega,
        String observacao,
        LocalDateTime criadoEm,
        List<ItemPedidoResponseDTO> itens
) {
    public static PedidoResponseDTO fromEntity(Pedido pedido) {
        var itensDTO = pedido.getItens().stream()
                .map(ItemPedidoResponseDTO::fromEntity)
                .toList();

        return new PedidoResponseDTO(
                pedido.getId(),
                pedido.getStatus(),
                pedido.getFormaPagamento(),
                pedido.getSubtotal(),
                pedido.getDesconto(),
                pedido.getValorTotal(),
                pedido.getEnderecoEntrega(),
                pedido.getObservacao(),
                pedido.getCriadoEm(),
                itensDTO
        );
    }
}