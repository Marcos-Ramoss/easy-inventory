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
@Table(name = "ocorrencias")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class Ocorrencia {

    @Id
    private UUID id;

    @Column(name = "inventario_id", nullable = false)
    private UUID inventarioId;

    @Column(name = "inventario_item_id")
    private UUID inventarioItemId;

    @Column(name = "codigo_informado", length = 80)
    private String codigoInformado;

    @Column(nullable = false, length = 40)
    private String tipo;

    @Column(nullable = false)
    private Integer quantidade;

    @Column(nullable = false, length = 30)
    private String status;

    @Column(length = 500)
    private String justificativa;

    @Column(name = "resolvido_por")
    private UUID resolvidoPor;

    @Column(name = "criado_em", nullable = false)
    private OffsetDateTime criadoEm;

    @Column(name = "resolvido_em")
    private OffsetDateTime resolvidoEm;
}
