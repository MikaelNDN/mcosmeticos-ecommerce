package com.example.catalogo.modules.cart.controller;

import com.example.catalogo.modules.account.model.Usuario;
import com.example.catalogo.modules.cart.dto.AdicionarItemCarrinhoDTO;
import com.example.catalogo.modules.cart.dto.AtualizarQuantidadeDTO;
import com.example.catalogo.modules.cart.dto.CarrinhoResponseDTO;
import com.example.catalogo.modules.cart.service.CarrinhoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/carrinho")
public class CarrinhoController {

    private final CarrinhoService carrinhoService;

    public CarrinhoController(CarrinhoService carrinhoService) {
        this.carrinhoService = carrinhoService;
    }

    @GetMapping
    public ResponseEntity<CarrinhoResponseDTO> buscar(@AuthenticationPrincipal Usuario usuario) {
        return ResponseEntity.ok(carrinhoService.buscarCarrinho(usuario));
    }

    @PostMapping("/itens")
    public ResponseEntity<CarrinhoResponseDTO> adicionarItem(
            @AuthenticationPrincipal Usuario usuario,
            @RequestBody @Valid AdicionarItemCarrinhoDTO dto) {
        return ResponseEntity.ok(carrinhoService.adicionarItem(usuario, dto));
    }

    @PatchMapping("/itens/{perfumeId}")
    public ResponseEntity<CarrinhoResponseDTO> atualizarQuantidade(
            @AuthenticationPrincipal Usuario usuario,
            @PathVariable UUID perfumeId,
            @RequestBody @Valid AtualizarQuantidadeDTO dto) {
        return ResponseEntity.ok(carrinhoService.atualizarQuantidade(usuario, perfumeId, dto.quantidade()));
    }

    @DeleteMapping("/itens/{perfumeId}")
    public ResponseEntity<CarrinhoResponseDTO> removerItem(
            @AuthenticationPrincipal Usuario usuario,
            @PathVariable UUID perfumeId) {
        return ResponseEntity.ok(carrinhoService.removerItem(usuario, perfumeId));
    }

    @DeleteMapping
    public ResponseEntity<Void> limpar(@AuthenticationPrincipal Usuario usuario) {
        carrinhoService.limparCarrinho(usuario);
        return ResponseEntity.noContent().build();
    }
}