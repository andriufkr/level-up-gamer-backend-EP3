package com.levelupgamer.backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record PedidoRequest(
        @NotEmpty(message = "El pedido debe incluir al menos un producto")
        @Valid
        List<DetallePedidoRequest> items
) {}