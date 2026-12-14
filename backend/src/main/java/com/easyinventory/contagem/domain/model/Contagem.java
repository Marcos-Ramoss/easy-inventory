package com.easyinventory.contagem.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "contagem")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Contagem {

    @Id
    private UUID id;

    @Column(name = "item_inventario_id", nullable = false)
    private UUID itemInventarioId;

    @Column(name = "inventario_id", nullable = false)
    private UUID inventarioId;

    @Column(name = "rodada_id", nullable = false)
    private UUID rodadaId;

    @Column(name = "numero_contagem", nullable = false)
    private Short numeroContagem;

    private Integer quantidade;

    @Column(name = "usuario_id")
    private UUID usuarioId;

    @Column(name = "data_hora")
    private OffsetDateTime dataHora;

    @Column(length = 255)
    private String observacao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatusContagemLinha status;

    @Column(name = "evento_cliente_id")
    private UUID eventoClienteId;

    @Version
    @Column(nullable = false)
    private Long versao;

    public Contagem(
            UUID id,
            UUID itemInventarioId,
            UUID inventarioId,
            UUID rodadaId,
            Short numeroContagem,
            UUID usuarioId,
            StatusContagemLinha status
    ) {
        this.id = id;
        this.itemInventarioId = itemInventarioId;
        this.inventarioId = inventarioId;
        this.rodadaId = rodadaId;
        this.numeroContagem = numeroContagem;
        this.usuarioId = usuarioId;
        this.status = status;
    }

    public void atribuirOperador(UUID usuarioId) {
        this.usuarioId = usuarioId;
    }

    public void registrarQuantidade(int novaQuantidade, UUID eventoClienteId, String observacao, OffsetDateTime instante) {
        this.quantidade = novaQuantidade;
        this.eventoClienteId = eventoClienteId;
        this.observacao = observacao;
        this.dataHora = instante;
        this.status = StatusContagemLinha.CONTADO;
    }
}
