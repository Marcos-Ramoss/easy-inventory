package com.easyinventory.contagem.infrastructure.repository;

import com.easyinventory.contagem.domain.model.Atribuicao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AtribuicaoRepository extends JpaRepository<Atribuicao, UUID> {
    List<Atribuicao> findByUsuarioId(UUID usuarioId);
    List<Atribuicao> findByContagemId(UUID contagemId);
    Optional<Atribuicao> findByContagemIdAndUsuarioId(UUID contagemId, UUID usuarioId);
}
