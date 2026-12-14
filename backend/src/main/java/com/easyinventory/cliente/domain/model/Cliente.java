package com.easyinventory.cliente.domain.model;

import com.easyinventory.cliente.domain.vo.Cnpj;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "cliente")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Cliente {

    @Id
    private UUID id;

    @Column(nullable = false, length = 150)
    private String nome;

    @Column(length = 30)
    private String cnpj;

    @Column(nullable = false, length = 30)
    private String status;

    @Column(name = "criado_em", nullable = false)
    private OffsetDateTime criadoEm;

    public Cliente(UUID id, String nome, String cnpj, String status, OffsetDateTime criadoEm) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome do cliente é obrigatório.");
        }
        this.id = id;
        this.nome = nome.trim();
        this.cnpj = Cnpj.normalizarOuNulo(cnpj);
        this.status = status;
        this.criadoEm = criadoEm;
    }
}
