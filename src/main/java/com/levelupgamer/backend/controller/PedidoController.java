package com.levelupgamer.backend.controller;

import com.levelupgamer.backend.dto.PedidoRequest;
import com.levelupgamer.backend.dto.PedidoResponse;
import com.levelupgamer.backend.service.PedidoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
@Tag(name = "Pedidos", description = "Creación de compras con validación/descuento de stock e historial")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @GetMapping
    @Operation(summary = "Listar todos los pedidos (solo ADMIN)")
    public ResponseEntity<List<PedidoResponse>> listarTodos() {
        return ResponseEntity.ok(pedidoService.listarTodos());
    }

    @GetMapping("/mios")
    @Operation(summary = "Listar pedidos del usuario autenticado")
    public ResponseEntity<List<PedidoResponse>> listarMios(Authentication auth) {
        return ResponseEntity.ok(pedidoService.listarPorUsuario(auth.getName()));
    }

    @PostMapping
    @Operation(summary = "Crear pedido para el usuario autenticado y descontar stock")
    public ResponseEntity<PedidoResponse> crear(Authentication auth,
                                                @Valid @RequestBody PedidoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pedidoService.crearPedido(auth.getName(), request));
    }
}