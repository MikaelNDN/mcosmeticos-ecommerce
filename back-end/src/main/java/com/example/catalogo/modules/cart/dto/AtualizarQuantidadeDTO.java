package com.example.catalogo.modules.cart.dto;

import jakarta.validation.constraints.Min;

public record AtualizarQuantidadeDTO(
        @Min(value = 1, message = "A quantidade mínima é 1")
        int quantidade
) {}