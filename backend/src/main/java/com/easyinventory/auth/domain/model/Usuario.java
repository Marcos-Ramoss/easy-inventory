package com.easyinventory.auth.domain.model;

import com.easyinventory.cliente.domain.vo.Cpf;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "usuario")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Usuario {

    @Id
    private UUID id;

    @Column(name = "cliente_id", nullable = false)
    private UUID clienteId;

    @Column(length = 20)
    private String cpf;

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(nullable = false, unique = true, length = 160)
    private String email;

    @Column(name = "senha_hash", nullable = false, length = 255)
    private String senhaHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private PerfilUsuario perfil;

    @Column(nullable = false, length = 30)
    private String status;

    @Column(name = "criado_em", nullable = false)
    private OffsetDateTime criadoEm;

    @Column(name = "criado_por")
    private UUID criadoPor;

    @Column(name = "alterado_em")
    private OffsetDateTime alteradoEm;

    @Column(name = "alterado_por")
    private UUID alteradoPor;

    public Usuario(
            UUID id,
            UUID clienteId,
            String cpf,
            String nome,
            String email,
            String senhaHash,
            PerfilUsuario perfil,
            String status,
            OffsetDateTime criadoEm,
            UUID criadoPor,
            OffsetDateTime alteradoEm,
            UUID alteradoPor) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome do usuário é obrigatório.");
        }
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("E-mail do usuário é obrigatório.");
        }
        this.id = id;
        this.clienteId = clienteId;
        this.cpf = Cpf.normalizarOuNulo(cpf);
        this.nome = nome.trim();
        this.email = email.trim().toLowerCase();
        this.senhaHash = senhaHash;
        this.perfil = perfil;
        this.status = status;
        this.criadoEm = criadoEm;
        this.criadoPor = criadoPor;
        this.alteradoEm = alteradoEm;
        this.alteradoPor = alteradoPor;
    }

    public boolean isAtivo() {
        return "ATIVO".equalsIgnoreCase(this.status);
    }

    public void atualizarDados(
            String nome,
            String cpf,
            PerfilUsuario perfil,
            String status,
            String novaSenhaHash,
            UUID alteradoPor
    ) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome do usuário é obrigatório.");
        }
        String statusNormalizado = status != null ? status.trim().toUpperCase() : "ATIVO";
        if (!"ATIVO".equals(statusNormalizado) && !"INATIVO".equals(statusNormalizado)) {
            throw new IllegalArgumentException("Status do usuário deve ser ATIVO ou INATIVO.");
        }
        this.nome = nome.trim();
        this.cpf = Cpf.normalizarOuNulo(cpf);
        this.perfil = perfil;
        this.status = statusNormalizado;
        if (novaSenhaHash != null && !novaSenhaHash.isBlank()) {
            this.senhaHash = novaSenhaHash;
        }
        this.alteradoEm = OffsetDateTime.now();
        this.alteradoPor = alteradoPor;
    }
}
