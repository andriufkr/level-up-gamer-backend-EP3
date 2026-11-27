package com.levelupgamer.backend.dto;

public record ProductoResponse(
        Long id,
        String codigo,
        String nombre,
        String descripcion,
        Integer precio,
        Integer stock,
        String imagenUrl,
        Boolean activo,
        Long categoriaId,
        String categoriaNombre
) {}