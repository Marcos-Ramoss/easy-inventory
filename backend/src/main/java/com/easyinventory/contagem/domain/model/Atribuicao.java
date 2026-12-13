package com.easyinventory.contagem.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@Table(name = "atribuicoes")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class Atribuicao {

    @Id
    private UUID id;

    @Column(name = "contagem_id", nullable = false)
    private UUID contagemId;

    @Column(name = "usuario_id", nullable = false)
    private UUID usuarioId;

    @Column(name = "local_id")
    private UUID localId;

    @Column(nullable = false, length = 30)
    private String status;
}
