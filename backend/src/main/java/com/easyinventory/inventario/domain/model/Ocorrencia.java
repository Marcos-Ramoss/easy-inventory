package com.easyinventory.inventario.domain.model;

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
@Table(name = "ocorrencia")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class Ocorrencia {

    @Id
    private UUID id;

    @Column(name = "inventario_id", nullable = false)
    private UUID inventarioId;

    @Column(name = "item_inventario_id")
    private UUID itemInventarioId;

    @Column(nullable = false, length = 40)
    private String tipo;

    @Column(nullable = false)
    private Integer quantidade;

    @Column(length = 500)
    private String justificativa;

    @Column(name = "resolvido_por")
    private UUID resolvidoPor;

    @Column(name = "criado_em", nullable = false)
    private OffsetDateTime criadoEm;
}
