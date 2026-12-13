package com.easyinventory.importacao.infrastructure.repository;

import com.easyinventory.importacao.domain.model.Importacao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ImportacaoRepository extends JpaRepository<Importacao, UUID> {
    List<Importacao> findByInventarioIdOrderByCriadoEmDesc(UUID inventarioId);
}
