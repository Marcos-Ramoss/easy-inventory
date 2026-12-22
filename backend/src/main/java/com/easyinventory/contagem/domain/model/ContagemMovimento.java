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
@Table(name = "contagem_movimento")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ContagemMovimento {

    @Id
    private UUID id;

    @Column(name = "inventario_id", nullable = false)
    private UUID inventarioId;

    @Column(name = "rodada_id", nullable = false)
    private UUID rodadaId;

    @Column(name = "item_inventario_id", nullable = false)
    private UUID itemInventarioId;

    @Column(name = "contagem_id", nullable = false)
    private UUID contagemId;

    @Column(name = "numero_contagem", nullable = false)
    private Short numeroContagem;

    @Column(name = "usuario_id", nullable = false)
    private UUID usuarioId;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_movimento", nullable = false, length = 30)
    private TipoMovimentoContagem tipoMovimento;

    @Column(name = "quantidade_anterior")
    private Integer quantidadeAnterior;

    @Column(name = "quantidade_informada", nullable = false)
    private Integer quantidadeInformada;

    @Column(name = "quantidade_nova", nullable = false)
    private Integer quantidadeNova;

    @Column(length = 255)
    private String observacao;

    @Column(name = "evento_cliente_id", nullable = false)
    private UUID eventoClienteId;

    @Column(name = "criado_em", nullable = false)
    private OffsetDateTime criadoEm;

    public ContagemMovimento(
            UUID id,
            UUID inventarioId,
            UUID rodadaId,
            UUID itemInventarioId,
            UUID contagemId,
            Short numeroContagem,
            UUID usuarioId,
            TipoMovimentoContagem tipoMovimento,
            Integer quantidadeAnterior,
            Integer quantidadeInformada,
            Integer quantidadeNova,
            String observacao,
            UUID eventoClienteId,
            OffsetDateTime criadoEm
    ) {
        this.id = id;
        this.inventarioId = inventarioId;
        this.rodadaId = rodadaId;
        this.itemInventarioId = itemInventarioId;
        this.contagemId = contagemId;
        this.numeroContagem = numeroContagem;
        this.usuarioId = usuarioId;
        this.tipoMovimento = tipoMovimento;
        this.quantidadeAnterior = quantidadeAnterior;
        this.quantidadeInformada = quantidadeInformada;
        this.quantidadeNova = quantidadeNova;
        this.observacao = observacao;
        this.eventoClienteId = eventoClienteId;
        this.criadoEm = criadoEm;
    }
}
