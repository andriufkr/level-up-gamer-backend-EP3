package com.levelupgamer.backend.service;

import com.levelupgamer.backend.dto.DetallePedidoRequest;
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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {

    @Mock
    private PedidoRepository pedidoRepository;

    @Mock
    private ProductoRepository productoRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private PedidoService pedidoService;

    @Test
    void crearPedido_deberiaDescontarStockYGuardarPedido() {
        Usuario usuario = mock(Usuario.class);
        when(usuario.getUsername()).thenReturn("cliente");

        Producto producto = mock(Producto.class);
        when(producto.getId()).thenReturn(1L);
        when(producto.getCodigo()).thenReturn("PROD-01");
        when(producto.getNombre()).thenReturn("Teclado Gamer");
        when(producto.getPrecio()).thenReturn(25000);
        when(producto.getStock()).thenReturn(10);

        DetallePedidoRequest item = mock(DetallePedidoRequest.class);
        when(item.productoId()).thenReturn(1L);
        when(item.cantidad()).thenReturn(2);

        PedidoRequest request = mock(PedidoRequest.class);
        when(request.items()).thenReturn(List.of(item));

        when(usuarioRepository.findByUsername("cliente")).thenReturn(Optional.of(usuario));
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));
        when(productoRepository.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        Pedido guardado = mock(Pedido.class);
        DetallePedido detalle = mock(DetallePedido.class);
        when(detalle.getProducto()).thenReturn(producto);
        when(detalle.getCantidad()).thenReturn(2);
        when(detalle.getPrecioUnitario()).thenReturn(25000);
        when(detalle.getSubtotal()).thenReturn(50000);

        when(guardado.getId()).thenReturn(1L);
        when(guardado.getFechaCreacion()).thenReturn(LocalDateTime.now());
        when(guardado.getTotal()).thenReturn(50000);
        when(guardado.getUsuario()).thenReturn(usuario);
        when(guardado.getDetalles()).thenReturn(List.of(detalle));
        when(pedidoRepository.save(any(Pedido.class))).thenReturn(guardado);

        PedidoResponse response = pedidoService.crearPedido("cliente", request);

        assertNotNull(response);
        assertEquals(50000, response.total());
        verify(producto).setStock(8);
        verify(productoRepository, times(1)).save(producto);
        verify(pedidoRepository, times(1)).save(any(Pedido.class));
    }

    @Test
    void crearPedido_deberiaLanzarExcepcionCuandoNoHayStockSuficiente() {
        Usuario usuario = mock(Usuario.class);
        Producto producto = mock(Producto.class);
        when(producto.getNombre()).thenReturn("Mouse Gamer");
        when(producto.getStock()).thenReturn(1);

        DetallePedidoRequest item = mock(DetallePedidoRequest.class);
        when(item.productoId()).thenReturn(1L);
        when(item.cantidad()).thenReturn(5);

        PedidoRequest request = mock(PedidoRequest.class);
        when(request.items()).thenReturn(List.of(item));

        when(usuarioRepository.findByUsername("cliente")).thenReturn(Optional.of(usuario));
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));

        assertThrows(BusinessRuleException.class, () -> pedidoService.crearPedido("cliente", request));
        verify(pedidoRepository, never()).save(any(Pedido.class));
    }

    @Test
    void crearPedido_deberiaLanzarExcepcionCuandoUsuarioNoExiste() {
        PedidoRequest request = mock(PedidoRequest.class);
        when(usuarioRepository.findByUsername("desconocido")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> pedidoService.crearPedido("desconocido", request));
    }
}