package com.easyinventory.catalogo.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "produto_codigos")
public class ProdutoCodigo {

    @Id
    private UUID id;

    @Column(name = "produto_id", nullable = false)
    private UUID produtoId;

    @Column(name = "empresa_id", nullable = false)
    private UUID empresaId;

    @Column(name = "codigo_barras", nullable = false, length = 80)
    private String codigoBarras;

    protected ProdutoCodigo() {
    }

    public ProdutoCodigo(UUID id, UUID produtoId, UUID empresaId, String codigoBarras) {
        this.id = id;
        this.produtoId = produtoId;
        this.empresaId = empresaId;
        this.codigoBarras = codigoBarras;
    }

    public UUID getId() {
        return id;
    }

    public UUID getProdutoId() {
        return produtoId;
    }

    public UUID getEmpresaId() {
        return empresaId;
    }

    public String getCodigoBarras() {
        return codigoBarras;
    }
}
