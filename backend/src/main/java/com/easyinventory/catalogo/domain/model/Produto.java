package com.easyinventory.catalogo.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "produtos")
public class Produto {

    @Id
    private UUID id;

    @Column(name = "empresa_id", nullable = false)
    private UUID empresaId;

    @Column(length = 80)
    private String sku;

    @Column(nullable = false, length = 200)
    private String descricao;

    @Column(nullable = false, length = 30)
    private String status;

    protected Produto() {
    }

    public Produto(UUID id, UUID empresaId, String sku, String descricao, String status) {
        this.id = id;
        this.empresaId = empresaId;
        this.sku = sku;
        this.descricao = descricao;
        this.status = status;
    }

    public UUID getId() {
        return id;
    }

    public UUID getEmpresaId() {
        return empresaId;
    }

    public String getSku() {
        return sku;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getStatus() {
        return status;
    }
}
