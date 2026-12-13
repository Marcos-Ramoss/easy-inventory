package com.easyinventory.empresa.infrastructure.repository;

import com.easyinventory.empresa.domain.model.Empresa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface EmpresaRepository extends JpaRepository<Empresa, UUID> {
    List<Empresa> findAllByIdInOrderByNomeAsc(List<UUID> ids);
}
