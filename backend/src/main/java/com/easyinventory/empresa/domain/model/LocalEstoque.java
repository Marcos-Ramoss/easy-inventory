package com.easyinventory.empresa.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "locais_estoque")
public class LocalEstoque {

    @Id
    private UUID id;

    @Column(name = "estoque_id", nullable = false)
    private UUID estoqueId;

    @Column(nullable = false, length = 60)
    private String codigo;

    @Column(length = 150)
    private String descricao;

    protected LocalEstoque() {
    }

    public LocalEstoque(UUID id, UUID estoqueId, String codigo, String descricao) {
        this.id = id;
        this.estoqueId = estoqueId;
        this.codigo = codigo;
        this.descricao = descricao;
    }

    public UUID getId() {
        return id;
    }

    public UUID getEstoqueId() {
        return estoqueId;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getDescricao() {
        return descricao;
    }
}
