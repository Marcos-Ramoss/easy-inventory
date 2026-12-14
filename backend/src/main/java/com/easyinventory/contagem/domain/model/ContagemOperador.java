package com.easyinventory.contagem.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "contagem_operador")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class ContagemOperador {

    @Id
    private UUID id;

    @Column(name = "rodada_id", nullable = false)
    private UUID rodadaId;

    @Column(name = "usuario_id", nullable = false)
    private UUID usuarioId;

    @Column(nullable = false)
    private boolean finalizada;

    @Column(name = "finalizada_em")
    private OffsetDateTime finalizadaEm;

    public void finalizar(OffsetDateTime instante) {
        this.finalizada = true;
        this.finalizadaEm = instante;
    }
}
