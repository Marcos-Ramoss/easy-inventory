package com.easyinventory.empresa.infrastructure.repository;

import com.easyinventory.empresa.domain.model.EmpresaUsuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EmpresaUsuarioRepository extends JpaRepository<EmpresaUsuario, UUID> {
    List<EmpresaUsuario> findByUsuarioId(UUID usuarioId);
    List<EmpresaUsuario> findByEmpresaId(UUID empresaId);
    Optional<EmpresaUsuario> findByEmpresaIdAndUsuarioId(UUID empresaId, UUID usuarioId);
    boolean existsByEmpresaIdAndUsuarioId(UUID empresaId, UUID usuarioId);
}
