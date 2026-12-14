package com.easyinventory.contagem.infrastructure.repository;

import com.easyinventory.contagem.domain.model.ContagemOperador;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ContagemOperadorRepository extends JpaRepository<ContagemOperador, UUID> {
    List<ContagemOperador> findByUsuarioId(UUID usuarioId);
    Optional<ContagemOperador> findByRodadaIdAndUsuarioId(UUID rodadaId, UUID usuarioId);
}
