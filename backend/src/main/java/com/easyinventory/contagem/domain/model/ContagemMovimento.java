package com.easyinventory.contagem.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "contagem_movimentos")
public class ContagemMovimento {

    @Id
    private UUID id;

    @Column(name = "contagem_item_id", nullable = false)
    private UUID contagemItemId;

    @Column(name = "evento_cliente_id", nullable = false)
    private UUID eventoClienteId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TipoMovimentoContagem tipo;

    @Column(name = "quantidade_delta", nullable = false)
    private Integer quantidadeDelta;

    @Column(name = "quantidade_anterior")
    private Integer quantidadeAnterior;

    @Column(name = "quantidade_nova", nullable = false)
    private Integer quantidadeNova;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private OrigemMovimentoContagem origem;

    @Column(length = 255)
    private String motivo;

    @Column(name = "usuario_id", nullable = false)
    private UUID usuarioId;

    @Column(name = "ocorrido_em", nullable = false)
    private OffsetDateTime ocorridoEm;

    @Column(name = "recebido_em", nullable = false)
    private OffsetDateTime recebidoEm;

    protected ContagemMovimento() {
    }

    public ContagemMovimento(
            UUID id,
            UUID contagemItemId,
            UUID eventoClienteId,
            TipoMovimentoContagem tipo,
            Integer quantidadeDelta,
            Integer quantidadeAnterior,
            Integer quantidadeNova,
            OrigemMovimentoContagem origem,
            String motivo,
            UUID usuarioId,
            OffsetDateTime ocorridoEm,
            OffsetDateTime recebidoEm
    ) {
        this.id = id;
        this.contagemItemId = contagemItemId;
        this.eventoClienteId = eventoClienteId;
        this.tipo = tipo;
        this.quantidadeDelta = quantidadeDelta;
        this.quantidadeAnterior = quantidadeAnterior;
        this.quantidadeNova = quantidadeNova;
        this.origem = origem;
        this.motivo = motivo;
        this.usuarioId = usuarioId;
        this.ocorridoEm = ocorridoEm;
        this.recebidoEm = recebidoEm;
    }

    public UUID getId() {
        return id;
    }

    public UUID getContagemItemId() {
        return contagemItemId;
    }

    public UUID getEventoClienteId() {
        return eventoClienteId;
    }

    public TipoMovimentoContagem getTipo() {
        return tipo;
    }

    public Integer getQuantidadeDelta() {
        return quantidadeDelta;
    }

    public Integer getQuantidadeAnterior() {
        return quantidadeAnterior;
    }

    public Integer getQuantidadeNova() {
        return quantidadeNova;
    }

    public OrigemMovimentoContagem getOrigem() {
        return origem;
    }

    public String getMotivo() {
        return motivo;
    }

    public UUID getUsuarioId() {
        return usuarioId;
    }

    public OffsetDateTime getOcorridoEm() {
        return ocorridoEm;
    }

    public OffsetDateTime getRecebidoEm() {
        return recebidoEm;
    }
}
