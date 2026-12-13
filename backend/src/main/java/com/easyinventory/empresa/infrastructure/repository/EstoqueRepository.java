package com.easyinventory.empresa.infrastructure.repository;

import com.easyinventory.empresa.domain.model.Estoque;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EstoqueRepository extends JpaRepository<Estoque, UUID> {
    List<Estoque> findByEmpresaIdOrderByNomeAsc(UUID empresaId);
    Optional<Estoque> findByIdAndEmpresaId(UUID id, UUID empresaId);
}
