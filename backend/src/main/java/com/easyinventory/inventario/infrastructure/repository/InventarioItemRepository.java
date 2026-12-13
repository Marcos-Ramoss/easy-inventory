package com.easyinventory.inventario.infrastructure.repository;

import com.easyinventory.inventario.domain.model.InventarioItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface InventarioItemRepository extends JpaRepository<InventarioItem, UUID> {
    List<InventarioItem> findByInventarioIdOrderByDescricaoSnapshotAsc(UUID inventarioId);
    long countByInventarioId(UUID inventarioId);
    void deleteByInventarioId(UUID inventarioId);
}
