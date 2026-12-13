package com.easyinventory.inventario.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "inventarios")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Inventario {

    @Id
    private UUID id;

    @Column(name = "empresa_id", nullable = false)
    private UUID empresaId;

    @Column(name = "estoque_id", nullable = false)
    private UUID estoqueId;

    @Column(nullable = false, length = 200)
    private String descricao;

    @Column(name = "data_referencia", nullable = false)
    private LocalDate dataReferencia;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatusInventario status;

    @Column(name = "criado_por", nullable = false)
    private UUID criadoPor;

    @Column(name = "criado_em", nullable = false)
    private OffsetDateTime criadoEm;

    @Column(name = "publicado_em")
    private OffsetDateTime publicadoEm;

    @Column(name = "encerrado_em")
    private OffsetDateTime encerradoEm;

    public Inventario(
            UUID id,
            UUID empresaId,
            UUID estoqueId,
            String descricao,
            LocalDate dataReferencia,
            StatusInventario status,
            UUID criadoPor,
            OffsetDateTime criadoEm
    ) {
        this.id = id;
        this.empresaId = empresaId;
        this.estoqueId = estoqueId;
        this.descricao = descricao;
        this.dataReferencia = dataReferencia;
        this.status = status;
        this.criadoPor = criadoPor;
        this.criadoEm = criadoEm;
    }

    public void publicar(OffsetDateTime instante) {
        this.status = StatusInventario.PUBLICADO;
        this.publicadoEm = instante;
    }

    public void encerrar(OffsetDateTime instante) {
        this.status = StatusInventario.ENCERRADO;
        this.encerradoEm = instante;
    }
}
