package com.easyinventory.contagem.infrastructure.repository;

import com.easyinventory.contagem.domain.model.ContagemMovimento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ContagemMovimentoRepository extends JpaRepository<ContagemMovimento, UUID> {

    List<ContagemMovimento> findByInventarioIdAndItemInventarioIdOrderByCriadoEmAsc(
            UUID inventarioId,
            UUID itemInventarioId
    );
}
