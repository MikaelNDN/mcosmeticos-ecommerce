package com.example.catalogo.modules.order.repository;

import com.example.catalogo.modules.order.model.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PedidoRepository extends JpaRepository<Pedido, UUID> {
    List<Pedido> findByUsuarioIdOrderByCriadoEmDesc(UUID usuarioId);
    Optional<Pedido> findByIdAndUsuarioId(UUID id, UUID usuarioId);
}