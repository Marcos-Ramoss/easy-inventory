package com.easyinventory.inventario.domain.model;

import com.easyinventory.inventario.domain.exception.InventarioStatusInvalidoException;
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
@Table(name = "inventario")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Inventario {

    @Id
    private UUID id;

    @Column(name = "cliente_id", nullable = false)
    private UUID clienteId;

    @Column(name = "usuario_id", nullable = false)
    private UUID usuarioId;

    @Column(nullable = false, length = 200)
    private String descricao;

    @Column(nullable = false)
    private LocalDate data;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatusInventario status;

    @Column(name = "criado_em", nullable = false)
    private OffsetDateTime criadoEm;

    @Column(name = "liberado_em")
    private OffsetDateTime liberadoEm;

    @Column(name = "finalizado_em")
    private OffsetDateTime finalizadoEm;

    public Inventario(
            UUID id,
            UUID clienteId,
            UUID usuarioId,
            String descricao,
            LocalDate data,
            StatusInventario status,
            OffsetDateTime criadoEm
    ) {
        this.id = id;
        this.clienteId = clienteId;
        this.usuarioId = usuarioId;
        this.descricao = descricao;
        this.data = data;
        this.status = status;
        this.criadoEm = criadoEm;
    }

    public void liberarParaContagem(OffsetDateTime instante) {
        if (this.status != StatusInventario.ABERTO) {
            throw new InventarioStatusInvalidoException(
                    "Somente inventários com status ABERTO podem ser liberados para contagem.");
        }
        this.status = StatusInventario.EM_CONTAGEM;
        this.liberadoEm = instante;
    }

    public void finalizar(OffsetDateTime instante) {
        if (this.status == StatusInventario.FINALIZADO) {
            throw new InventarioStatusInvalidoException("Este inventário já foi finalizado.");
        }
        this.status = StatusInventario.FINALIZADO;
        this.finalizadoEm = instante;
    }
}
