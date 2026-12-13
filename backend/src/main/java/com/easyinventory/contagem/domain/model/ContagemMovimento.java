package com.easyinventory.contagem.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "contagem_movimentos")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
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
}
