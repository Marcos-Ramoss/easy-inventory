package com.easyinventory.contagem.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "atribuicoes")
public class Atribuicao {

    @Id
    private UUID id;

    @Column(name = "contagem_id", nullable = false)
    private UUID contagemId;

    @Column(name = "usuario_id", nullable = false)
    private UUID usuarioId;

    @Column(name = "local_id")
    private UUID localId;

    @Column(nullable = false, length = 30)
    private String status;

    protected Atribuicao() {
    }

    public Atribuicao(UUID id, UUID contagemId, UUID usuarioId, UUID localId, String status) {
        this.id = id;
        this.contagemId = contagemId;
        this.usuarioId = usuarioId;
        this.localId = localId;
        this.status = status;
    }

    public UUID getId() {
        return id;
    }

    public UUID getContagemId() {
        return contagemId;
    }

    public UUID getUsuarioId() {
        return usuarioId;
    }

    public UUID getLocalId() {
        return localId;
    }

    public String getStatus() {
        return status;
    }
}
