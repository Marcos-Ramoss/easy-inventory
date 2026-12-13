package com.easyinventory.contagem.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "contagem_itens")
public class ContagemItem {

    @Id
    private UUID id;

    @Column(name = "contagem_id", nullable = false)
    private UUID contagemId;

    @Column(name = "inventario_item_id", nullable = false)
    private UUID inventarioItemId;

    @Column(name = "atribuicao_id")
    private UUID atribuicaoId;

    @Column(name = "quantidade_contada")
    private Integer quantidadeContada;

    @Column(name = "contado_por")
    private UUID contadoPor;

    @Column(name = "contado_em")
    private OffsetDateTime contadoEm;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatusContagemItem status;

    @Version
    @Column(nullable = false)
    private Long versao;

    protected ContagemItem() {
    }

    public ContagemItem(
            UUID id,
            UUID contagemId,
            UUID inventarioItemId,
            UUID atribuicaoId,
            StatusContagemItem status
    ) {
        this.id = id;
        this.contagemId = contagemId;
        this.inventarioItemId = inventarioItemId;
        this.atribuicaoId = atribuicaoId;
        this.status = status;
    }

    public void atribuir(UUID atribuicaoId) {
        this.atribuicaoId = atribuicaoId;
    }

    public void registrarContagem(int novaQuantidade, UUID usuarioId, OffsetDateTime instante) {
        this.quantidadeContada = novaQuantidade;
        this.contadoPor = usuarioId;
        this.contadoEm = instante;
        this.status = StatusContagemItem.CONTADO;
    }

    public UUID getId() {
        return id;
    }

    public UUID getContagemId() {
        return contagemId;
    }

    public UUID getInventarioItemId() {
        return inventarioItemId;
    }

    public UUID getAtribuicaoId() {
        return atribuicaoId;
    }

    public Integer getQuantidadeContada() {
        return quantidadeContada;
    }

    public UUID getContadoPor() {
        return contadoPor;
    }

    public OffsetDateTime getContadoEm() {
        return contadoEm;
    }

    public StatusContagemItem getStatus() {
        return status;
    }

    public Long getVersao() {
        return versao;
    }
}
