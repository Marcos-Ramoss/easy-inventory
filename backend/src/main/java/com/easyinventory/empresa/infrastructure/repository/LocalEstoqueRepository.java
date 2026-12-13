package com.easyinventory.empresa.infrastructure.repository;

import com.easyinventory.empresa.domain.model.LocalEstoque;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface LocalEstoqueRepository extends JpaRepository<LocalEstoque, UUID> {
    Optional<LocalEstoque> findByEstoqueIdAndCodigoIgnoreCase(UUID estoqueId, String codigo);
}
