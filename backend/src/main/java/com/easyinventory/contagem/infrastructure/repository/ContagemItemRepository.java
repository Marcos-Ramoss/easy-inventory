package com.easyinventory.contagem.infrastructure.repository;

import com.easyinventory.contagem.domain.model.ContagemItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ContagemItemRepository extends JpaRepository<ContagemItem, UUID> {
    List<ContagemItem> findByContagemId(UUID contagemId);
    List<ContagemItem> findByContagemIdAndAtribuicaoId(UUID contagemId, UUID atribuicaoId);
    Optional<ContagemItem> findByIdAndContagemId(UUID id, UUID contagemId);
    long countByAtribuicaoId(UUID atribuicaoId);
    long countByAtribuicaoIdAndQuantidadeContadaIsNotNull(UUID atribuicaoId);
}
