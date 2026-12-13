package com.easyinventory.inventario.infrastructure.repository;

import com.easyinventory.inventario.domain.model.Inventario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface InventarioRepository extends JpaRepository<Inventario, UUID> {
    List<Inventario> findByEmpresaIdOrderByCriadoEmDesc(UUID empresaId);
}
