package com.example.catalogo.modules.order.dto;

import com.example.catalogo.modules.order.model.FormaPagamento;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CriarPedidoDTO(
        @NotNull(message = "A forma de pagamento é obrigatória")
        FormaPagamento formaPagamento,

        @NotBlank(message = "O endereço de entrega é obrigatório")
        @Size(max = 300, message = "O endereço deve ter no máximo 300 caracteres")
        String enderecoEntrega,

        @Size(max = 500, message = "A observação deve ter no máximo 500 caracteres")
        String observacao
) {}