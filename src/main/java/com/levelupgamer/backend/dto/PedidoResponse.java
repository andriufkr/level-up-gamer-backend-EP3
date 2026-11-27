package com.levelupgamer.backend.dto;

import java.time.LocalDateTime;
import java.util.List;

public record PedidoResponse(
        Long id,
        LocalDateTime fechaCreacion,
        String estado,
        Integer total,
        String usuarioUsername,
        List<DetallePedidoResponse> items
) {}