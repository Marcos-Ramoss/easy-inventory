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
@Table(name = "contagem_rodada")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class ContagemRodada {

    @Id
    private UUID id;

    @Column(name = "inventario_id", nullable = false)
    private UUID inventarioId;

    @Column(name = "numero_contagem", nullable = false)
    private Short numeroContagem;

    @Column(nullable = false)
    private boolean fechada;

    @Column(name = "data_hora_inicio", nullable = false)
    private OffsetDateTime dataHoraInicio;

    @Column(name = "data_hora_fim")
    private OffsetDateTime dataHoraFim;

    @Column(name = "fechada_por")
    private UUID fechadaPor;

    public void fechar(UUID usuarioId, OffsetDateTime instante) {
        if (this.fechada) {
            return;
        }
        this.fechada = true;
        this.fechadaPor = usuarioId;
        this.dataHoraFim = instante;
    }
}
