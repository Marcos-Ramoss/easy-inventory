package com.easyinventory.empresa.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "empresas")
public class Empresa {

    @Id
    private UUID id;

    @Column(nullable = false, length = 150)
    private String nome;

    @Column(length = 30)
    private String documento;

    @Column(nullable = false, length = 30)
    private String status;

    @Column(name = "criado_em", nullable = false)
    private OffsetDateTime criadoEm;

    protected Empresa() {
    }

    public Empresa(UUID id, String nome, String documento, String status, OffsetDateTime criadoEm) {
        this.id = id;
        this.nome = nome;
        this.documento = documento;
        this.status = status;
        this.criadoEm = criadoEm;
    }

    public UUID getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getDocumento() {
        return documento;
    }

    public String getStatus() {
        return status;
    }

    public OffsetDateTime getCriadoEm() {
        return criadoEm;
    }
}
