package com.example.catalogo.modules.order.controller;

import com.example.catalogo.modules.account.model.Usuario;
import com.example.catalogo.modules.order.dto.AtualizarStatusPedidoDTO;
import com.example.catalogo.modules.order.dto.CriarPedidoDTO;
import com.example.catalogo.modules.order.dto.PedidoResponseDTO;
import com.example.catalogo.modules.order.service.PedidoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @PostMapping
    public ResponseEntity<PedidoResponseDTO> finalizarPedido(
            @AuthenticationPrincipal Usuario usuario,
            @RequestBody @Valid CriarPedidoDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(pedidoService.finalizarPedido(usuario, dto));
    }

    @GetMapping
    public ResponseEntity<List<PedidoResponseDTO>> listarMeusPedidos(@AuthenticationPrincipal Usuario usuario) {
        return ResponseEntity.ok(pedidoService.listarMeusPedidos(usuario));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PedidoResponseDTO> buscarPorId(
            @AuthenticationPrincipal Usuario usuario,
            @PathVariable UUID id) {
        return ResponseEntity.ok(pedidoService.buscarPorId(usuario, id));
    }

    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<PedidoResponseDTO> cancelar(
            @AuthenticationPrincipal Usuario usuario,
            @PathVariable UUID id) {
        return ResponseEntity.ok(pedidoService.cancelarMeuPedido(usuario, id));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<PedidoResponseDTO> atualizarStatus(
            @PathVariable UUID id,
            @RequestBody @Valid AtualizarStatusPedidoDTO dto) {
        return ResponseEntity.ok(pedidoService.atualizarStatusAdmin(id, dto.status()));
    }
}