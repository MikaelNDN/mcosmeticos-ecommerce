package com.example.catalogo.modules.cart.dto;

import com.example.catalogo.modules.cart.model.Carrinho;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record CarrinhoResponseDTO(
        UUID carrinhoId,
        List<ItemCarrinhoResponseDTO> itens,
        int quantidadeTotalItens,
        BigDecimal total,
        BigDecimal totalComDesconto
) {
    public static CarrinhoResponseDTO fromEntity(Carrinho carrinho) {
        var itensDTO = carrinho.getItens().stream()
                .map(ItemCarrinhoResponseDTO::fromEntity)
                .toList();

        int qtdTotal = itensDTO.stream()
                .mapToInt(ItemCarrinhoResponseDTO::quantidade)
                .sum();

        BigDecimal total = itensDTO.stream()
                .map(ItemCarrinhoResponseDTO::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalComDesconto = itensDTO.stream()
                .map(ItemCarrinhoResponseDTO::subtotalComDesconto)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new CarrinhoResponseDTO(
                carrinho.getId(),
                itensDTO,
                qtdTotal,
                total,
                totalComDesconto
        );
    }
}