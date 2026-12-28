package com.easyinventory.contagem.infrastructure.repository;

import com.easyinventory.contagem.domain.model.Contagem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ContagemRepository extends JpaRepository<Contagem, UUID> {
    List<Contagem> findByInventarioId(UUID inventarioId);
    List<Contagem> findByRodadaId(UUID rodadaId);
    List<Contagem> findByRodadaIdAndUsuarioId(UUID rodadaId, UUID usuarioId);
    List<Contagem> findByRodadaIdAndUsuarioIdIsNull(UUID rodadaId);
    Optional<Contagem> findByIdAndRodadaId(UUID id, UUID rodadaId);
    long countByRodadaIdAndUsuarioId(UUID rodadaId, UUID usuarioId);
    long countByRodadaIdAndUsuarioIdAndQuantidadeIsNotNull(UUID rodadaId, UUID usuarioId);
}
