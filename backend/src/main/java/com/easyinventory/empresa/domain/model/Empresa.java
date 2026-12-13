package com.easyinventory.empresa.domain.model;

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
@Table(name = "empresas")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class Empresa {

    @Id
    private UUID id;

    @Column(nullable = false, length = 150)
    private String nome;

    @Column(length = 30)
    private String documento;

    @Column(nullable = false, length = 30)
    private String status;

    @Column(name = "criado_em", nullable = false)
    private OffsetDateTime criadoEm;
}
