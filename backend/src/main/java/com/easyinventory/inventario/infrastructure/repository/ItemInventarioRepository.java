package com.easyinventory.inventario.infrastructure.repository;

import com.easyinventory.inventario.domain.model.ItemInventario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ItemInventarioRepository extends JpaRepository<ItemInventario, UUID> {
    List<ItemInventario> findByInventarioIdOrderByLinhaAsc(UUID inventarioId);
    long countByInventarioId(UUID inventarioId);
    void deleteByInventarioId(UUID inventarioId);
}
