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

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "inventario_itens")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class InventarioItem {

    @Id
    private UUID id;

    @Column(name = "inventario_id", nullable = false)
    private UUID inventarioId;

    @Column(name = "produto_id", nullable = false)
    private UUID produtoId;

    @Column(name = "local_id")
    private UUID localId;

    @Column(name = "descricao_snapshot", nullable = false, length = 200)
    private String descricaoSnapshot;

    @Column(name = "quantidade_original", nullable = false)
    private Integer quantidadeOriginal;

    @Column(name = "quantidade_validada")
    private Integer quantidadeValidada;

    @Column(name = "etapa_atual")
    private Short etapaAtual;

    @Column(name = "etapa_validacao")
    private Short etapaValidacao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatusInventarioItem status;

    @Column(name = "validado_em")
    private OffsetDateTime validadoEm;

    @Column(name = "validado_por")
    private UUID validadoPor;

    public InventarioItem(
            UUID id,
            UUID inventarioId,
            UUID produtoId,
            UUID localId,
            String descricaoSnapshot,
            Integer quantidadeOriginal,
            StatusInventarioItem status
    ) {
        this.id = id;
        this.inventarioId = inventarioId;
        this.produtoId = produtoId;
        this.localId = localId;
        this.descricaoSnapshot = descricaoSnapshot;
        this.quantidadeOriginal = quantidadeOriginal;
        this.status = status;
    }

    public void iniciarPrimeiraEtapa() {
        this.etapaAtual = 1;
        this.status = StatusInventarioItem.EM_CONTAGEM;
    }

    public void validarNaEtapa(int quantidade, short etapa, UUID usuarioId, OffsetDateTime instante) {
        this.quantidadeValidada = quantidade;
        this.etapaValidacao = etapa;
        this.validadoPor = usuarioId;
        this.validadoEm = instante;
        this.status = StatusInventarioItem.VALIDADO;
    }

    public void enviarParaRecontagem(short proximaEtapa) {
        this.etapaAtual = proximaEtapa;
        this.status = StatusInventarioItem.RECONTAGEM;
    }

    public void enviarParaAnaliseSupervisor() {
        this.status = StatusInventarioItem.ANALISE_SUPERVISOR;
    }
}
