package com.example.catalogo.modules.cart.repository;

import com.example.catalogo.modules.cart.model.Carrinho;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface CarrinhoRepository extends JpaRepository<Carrinho, UUID> {
    Optional<Carrinho> findByUsuarioId(UUID usuarioId);
}