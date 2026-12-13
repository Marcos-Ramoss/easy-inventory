package com.easyinventory.empresa.domain.model;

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
@Table(name = "locais_estoque")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class LocalEstoque {

    @Id
    private UUID id;

    @Column(name = "estoque_id", nullable = false)
    private UUID estoqueId;

    @Column(nullable = false, length = 60)
    private String codigo;

    @Column(length = 150)
    private String descricao;
}
