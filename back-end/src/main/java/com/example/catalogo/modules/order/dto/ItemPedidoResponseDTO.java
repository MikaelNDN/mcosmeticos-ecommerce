package com.example.catalogo.modules.order.dto;

import com.example.catalogo.modules.order.model.ItemPedido;

import java.math.BigDecimal;
import java.util.UUID;

public record ItemPedidoResponseDTO(
        UUID perfumeId,
        String nomePerfume,
        String marcaPerfume,
        BigDecimal precoUnitario,
        int quantidade,
        BigDecimal subtotal
) {
    public static ItemPedidoResponseDTO fromEntity(ItemPedido item) {
        return new ItemPedidoResponseDTO(
                item.getPerfume().getId(),
                item.getNomePerfume(),
                item.getMarcaPerfume(),
                item.getPrecoUnitario(),
                item.getQuantidade(),
                item.getSubtotal()
        );
    }
}