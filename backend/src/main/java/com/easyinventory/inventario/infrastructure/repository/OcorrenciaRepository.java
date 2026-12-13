package com.easyinventory.inventario.infrastructure.repository;

import com.easyinventory.inventario.domain.model.Ocorrencia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface OcorrenciaRepository extends JpaRepository<Ocorrencia, UUID> {
}
