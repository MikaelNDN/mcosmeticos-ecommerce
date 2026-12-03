package com.example.catalogo.modules.cart.dto;

import com.example.catalogo.modules.cart.model.ItemCarrinho;

import java.math.BigDecimal;
import java.util.UUID;

public record ItemCarrinhoResponseDTO(
        UUID perfumeId,
        String nome,
        String marca,
        String imagemUrl,
        BigDecimal precoUnitario,
        BigDecimal precoUnitarioComDesconto,
        int quantidade,
        int estoqueDisponivel,
        BigDecimal subtotal,
        BigDecimal subtotalComDesconto
) {
    public static ItemCarrinhoResponseDTO fromEntity(ItemCarrinho item) {
        var p = item.getPerfume();
        var qtd = BigDecimal.valueOf(item.getQuantidade());
        var precoUnit = p.getPreco();
        var precoDesc = p.getPrecoComDesconto();

        return new ItemCarrinhoResponseDTO(
                p.getId(),
                p.getNome(),
                p.getMarca(),
                p.getImagemUrl(),
                precoUnit,
                precoDesc,
                item.getQuantidade(),
                p.getEstoque(),
                precoUnit.multiply(qtd),
                precoDesc.multiply(qtd)
        );
    }
}