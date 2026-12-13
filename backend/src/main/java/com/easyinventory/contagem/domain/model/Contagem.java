package com.easyinventory.contagem.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "contagens")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Contagem {

    @Id
    private UUID id;

    @Column(name = "inventario_id", nullable = false)
    private UUID inventarioId;

    @Column(name = "numero_etapa", nullable = false)
    private Short numeroEtapa;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatusContagem status;

    @Column(name = "iniciado_em")
    private OffsetDateTime iniciadoEm;

    @Column(name = "encerrado_em")
    private OffsetDateTime encerradoEm;

    @Column(name = "encerrado_por")
    private UUID encerradoPor;

    public Contagem(UUID id, UUID inventarioId, Short numeroEtapa, StatusContagem status, OffsetDateTime iniciadoEm) {
        this.id = id;
        this.inventarioId = inventarioId;
        this.numeroEtapa = numeroEtapa;
        this.status = status;
        this.iniciadoEm = iniciadoEm;
    }

    public void iniciarSeAberta(OffsetDateTime instante) {
        if (this.status == StatusContagem.ABERTA) {
            this.status = StatusContagem.EM_ANDAMENTO;
            this.iniciadoEm = instante;
        }
    }

    public void encerrar(UUID usuarioId, OffsetDateTime instante) {
        this.status = StatusContagem.ENCERRADA;
        this.encerradoPor = usuarioId;
        this.encerradoEm = instante;
    }
}
