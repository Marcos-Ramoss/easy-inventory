package com.easyinventory.contagem.infrastructure.repository;

import com.easyinventory.contagem.domain.model.ContagemRodada;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ContagemRodadaRepository extends JpaRepository<ContagemRodada, UUID> {
    List<ContagemRodada> findByInventarioIdOrderByNumeroContagemAsc(UUID inventarioId);
    List<ContagemRodada> findByInventarioIdInOrderByDataHoraInicioDesc(List<UUID> inventarioIds);
}
