package com.easyinventory.contagem.infrastructure.repository;

import com.easyinventory.contagem.domain.model.Contagem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ContagemRepository extends JpaRepository<Contagem, UUID> {
    List<Contagem> findByInventarioIdOrderByNumeroEtapaAsc(UUID inventarioId);
    Optional<Contagem> findByInventarioIdAndNumeroEtapa(UUID inventarioId, Short numeroEtapa);
}
