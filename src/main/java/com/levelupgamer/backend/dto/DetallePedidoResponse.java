package com.levelupgamer.backend.dto;

public record DetallePedidoResponse(
        Long productoId,
        String productoCodigo,
        String productoNombre,
        Integer cantidad,
        Integer precioUnitario,
        Integer subtotal
) {}