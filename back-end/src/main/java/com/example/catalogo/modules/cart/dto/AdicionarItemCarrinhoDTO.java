package com.example.catalogo.modules.cart.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record AdicionarItemCarrinhoDTO(
        @NotNull(message = "O ID do perfume é obrigatório")
        UUID perfumeId,

        @Min(value = 1, message = "A quantidade mínima é 1")
        int quantidade
) {}