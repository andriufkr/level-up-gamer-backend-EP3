package com.levelupgamer.backend.service;

import com.levelupgamer.backend.dto.CategoriaRequest;
import com.levelupgamer.backend.dto.CategoriaResponse;
import com.levelupgamer.backend.exception.BusinessRuleException;
import com.levelupgamer.backend.exception.ResourceNotFoundException;
import com.levelupgamer.backend.model.Categoria;
import com.levelupgamer.backend.repository.CategoriaRepository;
import com.levelupgamer.backend.repository.ProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;

    public CategoriaService(CategoriaRepository categoriaRepository, ProductoRepository productoRepository) {
        this.categoriaRepository = categoriaRepository;
        this.productoRepository = productoRepository;
    }

    @Transactional(readOnly = true)
    public List<CategoriaResponse> listarTodas() {
        return categoriaRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public CategoriaResponse obtenerPorId(Long id) {
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada con id: " + id));
        return toResponse(categoria);
    }

    @Transactional
    public CategoriaResponse crear(CategoriaRequest request) {
        String nombreLimpio = request.nombre().trim();
        if (categoriaRepository.existsByNombreIgnoreCase(nombreLimpio)) {
            throw new BusinessRuleException("Ya existe una categoría con el nombre: " + nombreLimpio);
        }
        Categoria nueva = new Categoria(nombreLimpio, request.descripcion());
        return toResponse(categoriaRepository.save(nueva));
    }

    @Transactional
    public CategoriaResponse actualizar(Long id, CategoriaRequest request) {
        Categoria existente = categoriaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada con id: " + id));

        String nombreLimpio = request.nombre().trim();
        categoriaRepository.findByNombreIgnoreCase(nombreLimpio)
                .filter(otra -> !otra.getId().equals(id))
                .ifPresent(otra -> {
                    throw new BusinessRuleException("Ya existe otra categoría con el nombre: " + nombreLimpio);
                });

        existente.setNombre(nombreLimpio);
        existente.setDescripcion(request.descripcion());
        return toResponse(categoriaRepository.save(existente));
    }

    @Transactional
    public void eliminar(Long id) {
        if (!categoriaRepository.existsById(id)) {
            throw new ResourceNotFoundException("Categoría no encontrada con id: " + id);
        }
        if (productoRepository.existsByCategoriaId(id)) {
            throw new BusinessRuleException("No se puede eliminar la categoría porque tiene productos asociados");
        }
        categoriaRepository.deleteById(id);
    }

    private CategoriaResponse toResponse(Categoria c) {
        return new CategoriaResponse(c.getId(), c.getNombre(), c.getDescripcion());
    }
}