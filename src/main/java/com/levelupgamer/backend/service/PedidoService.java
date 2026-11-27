package com.levelupgamer.backend.service;

import com.levelupgamer.backend.dto.DetallePedidoRequest;
import com.levelupgamer.backend.dto.DetallePedidoResponse;
import com.levelupgamer.backend.dto.PedidoRequest;
import com.levelupgamer.backend.dto.PedidoResponse;
import com.levelupgamer.backend.exception.BusinessRuleException;
import com.levelupgamer.backend.exception.ResourceNotFoundException;
import com.levelupgamer.backend.model.DetallePedido;
import com.levelupgamer.backend.model.Pedido;
import com.levelupgamer.backend.model.Producto;
import com.levelupgamer.backend.model.Usuario;
import com.levelupgamer.backend.repository.PedidoRepository;
import com.levelupgamer.backend.repository.ProductoRepository;
import com.levelupgamer.backend.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    public PedidoService(PedidoRepository pedidoRepository,
                         ProductoRepository productoRepository,
                         UsuarioRepository usuarioRepository) {
        this.pedidoRepository = pedidoRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public PedidoResponse crearPedido(String username, PedidoRequest request) {
        Usuario usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + username));

        Pedido pedido = new Pedido();
        pedido.setUsuario(usuario);
        int total = 0;

        for (DetallePedidoRequest item : request.items()) {
            Producto producto = productoRepository.findById(item.productoId())
                    .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con id: " + item.productoId()));

            if (producto.getStock() < item.cantidad()) {
                throw new BusinessRuleException(
                        "Stock insuficiente para '" + producto.getNombre() +
                        "'. Disponible: " + producto.getStock() + ", solicitado: " + item.cantidad()
                );
            }

            // Descuento real de stock en base de datos
            producto.setStock(producto.getStock() - item.cantidad());
            productoRepository.save(producto);

            DetallePedido detalle = new DetallePedido();
            detalle.setProducto(producto);
            detalle.setCantidad(item.cantidad());
            detalle.setPrecioUnitario(producto.getPrecio());
            detalle.setSubtotal(producto.getPrecio() * item.cantidad());

            pedido.agregarDetalle(detalle);
            total += detalle.getSubtotal();
        }

        pedido.setTotal(total);
        Pedido guardado = pedidoRepository.save(pedido);
        return toResponse(guardado);
    }

    @Transactional(readOnly = true)
    public List<PedidoResponse> listarPorUsuario(String username) {
        Usuario usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + username));
        return pedidoRepository.findByUsuarioIdOrderByFechaCreacionDesc(usuario.getId())
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<PedidoResponse> listarTodos() {
        return pedidoRepository.findAllByOrderByFechaCreacionDesc()
                .stream().map(this::toResponse).toList();
    }

    private PedidoResponse toResponse(Pedido p) {
        List<DetallePedidoResponse> items = p.getDetalles().stream()
                .map(d -> new DetallePedidoResponse(
                        d.getProducto().getId(),
                        d.getProducto().getCodigo(),
                        d.getProducto().getNombre(),
                        d.getCantidad(),
                        d.getPrecioUnitario(),
                        d.getSubtotal()
                )).toList();

        return new PedidoResponse(
                p.getId(),
                p.getFechaCreacion(),
                p.getEstado(),
                p.getTotal(),
                p.getUsuario().getUsername(),
                items
        );
    }
}