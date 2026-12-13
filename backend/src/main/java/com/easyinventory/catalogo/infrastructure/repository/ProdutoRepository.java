package com.easyinventory.catalogo.infrastructure.repository;

import com.easyinventory.catalogo.domain.model.Produto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ProdutoRepository extends JpaRepository<Produto, UUID> {
    Optional<Produto> findByEmpresaIdAndSkuIgnoreCase(UUID empresaId, String sku);
}
