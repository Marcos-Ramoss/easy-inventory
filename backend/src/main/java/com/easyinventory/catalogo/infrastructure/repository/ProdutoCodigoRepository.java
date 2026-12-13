package com.easyinventory.catalogo.infrastructure.repository;

import com.easyinventory.catalogo.domain.model.ProdutoCodigo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProdutoCodigoRepository extends JpaRepository<ProdutoCodigo, UUID> {
    Optional<ProdutoCodigo> findByEmpresaIdAndCodigoBarras(UUID empresaId, String codigoBarras);
    List<ProdutoCodigo> findByProdutoId(UUID produtoId);
}
