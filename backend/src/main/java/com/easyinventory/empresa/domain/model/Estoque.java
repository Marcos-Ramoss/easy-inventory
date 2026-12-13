package com.easyinventory.empresa.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "estoques")
public class Estoque {

    @Id
    private UUID id;

    @Column(name = "empresa_id", nullable = false)
    private UUID empresaId;

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(length = 255)
    private String endereco;

    protected Estoque() {
    }

    public Estoque(UUID id, UUID empresaId, String nome, String endereco) {
        this.id = id;
        this.empresaId = empresaId;
        this.nome = nome;
        this.endereco = endereco;
    }

    public UUID getId() {
        return id;
    }

    public UUID getEmpresaId() {
        return empresaId;
    }

    public String getNome() {
        return nome;
    }

    public String getEndereco() {
        return endereco;
    }
}
