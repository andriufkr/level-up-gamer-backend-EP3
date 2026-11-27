package com.levelupgamer.backend.service;

import com.levelupgamer.backend.dto.ProductoRequest;
import com.levelupgamer.backend.dto.ProductoResponse;
import com.levelupgamer.backend.exception.BusinessRuleException;
import com.levelupgamer.backend.exception.ResourceNotFoundException;
import com.levelupgamer.backend.model.Categoria;
import com.levelupgamer.backend.model.Producto;
import com.levelupgamer.backend.repository.CategoriaRepository;
import com.levelupgamer.backend.repository.ProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;

    public ProductoService(ProductoRepository productoRepository, CategoriaRepository categoriaRepository) {
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
    }

    @Transactional(readOnly = true)
    public List<ProductoResponse> listar(Long categoriaId, String busqueda) {
        List<Producto> productos;
        if (categoriaId != null) {
            productos = productoRepository.findByCategoriaId(categoriaId);
        } else if (busqueda != null && !busqueda.isBlank()) {
            productos = productoRepository.findByNombreContainingIgnoreCase(busqueda.trim());
        } else {
            productos = productoRepository.findAll();
        }
        return productos.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ProductoResponse obtenerPorId(Long id) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con id: " + id));
        return toResponse(producto);
    }

    @Transactional
    public ProductoResponse crear(ProductoRequest request) {
        String codigoLimpio = request.codigo().trim().toUpperCase();
        if (productoRepository.existsByCodigoIgnoreCase(codigoLimpio)) {
            throw new BusinessRuleException("Ya existe un producto con el código SKU: " + codigoLimpio);
        }

        Categoria categoria = categoriaRepository.findById(request.categoriaId())
                .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada con id: " + request.categoriaId()));

        Producto nuevo = new Producto(
                codigoLimpio,
                request.nombre().trim(),
                request.descripcion(),
                request.precio(),
                request.stock(),
                request.imagenUrl(),
                categoria
        );
        return toResponse(productoRepository.save(nuevo));
    }

    @Transactional
    public ProductoResponse actualizar(Long id, ProductoRequest request) {
        Producto existente = productoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con id: " + id));

        String codigoLimpio = request.codigo().trim().toUpperCase();
        productoRepository.findByCodigoIgnoreCase(codigoLimpio)
                .filter(otro -> !otro.getId().equals(id))
                .ifPresent(otro -> {
                    throw new BusinessRuleException("Ya existe otro producto con el código SKU: " + codigoLimpio);
                });

        Categoria categoria = categoriaRepository.findById(request.categoriaId())
                .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada con id: " + request.categoriaId()));

        existente.setCodigo(codigoLimpio);
        existente.setNombre(request.nombre().trim());
        existente.setDescripcion(request.descripcion());
        existente.setPrecio(request.precio());
        existente.setStock(request.stock());
        existente.setImagenUrl(request.imagenUrl());
        existente.setCategoria(categoria);

        return toResponse(productoRepository.save(existente));
    }

    @Transactional
    public void eliminar(Long id) {
        if (!productoRepository.existsById(id)) {
            throw new ResourceNotFoundException("Producto no encontrado con id: " + id);
        }
        productoRepository.deleteById(id);
    }

    private ProductoResponse toResponse(Producto p) {
        return new ProductoResponse(
                p.getId(),
                p.getCodigo(),
                p.getNombre(),
                p.getDescripcion(),
                p.getPrecio(),
                p.getStock(),
                p.getImagenUrl(),
                p.getActivo(),
                p.getCategoria().getId(),
                p.getCategoria().getNombre()
        );
    }
}