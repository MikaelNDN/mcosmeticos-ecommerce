package com.example.catalogo.modules.order.dto;

import com.example.catalogo.modules.order.model.StatusPedido;
import jakarta.validation.constraints.NotNull;

public record AtualizarStatusPedidoDTO(
        @NotNull(message = "O novo status é obrigatório")
        StatusPedido status
) {}