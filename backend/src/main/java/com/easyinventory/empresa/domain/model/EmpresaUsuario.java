package com.easyinventory.empresa.domain.model;

import com.easyinventory.auth.domain.model.PerfilUsuario;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "empresa_usuarios")
public class EmpresaUsuario {

    @Id
    private UUID id;

    @Column(name = "empresa_id", nullable = false)
    private UUID empresaId;

    @Column(name = "usuario_id", nullable = false)
    private UUID usuarioId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private PerfilUsuario perfil;

    protected EmpresaUsuario() {
    }

    public EmpresaUsuario(UUID id, UUID empresaId, UUID usuarioId, PerfilUsuario perfil) {
        this.id = id;
        this.empresaId = empresaId;
        this.usuarioId = usuarioId;
        this.perfil = perfil;
    }

    public UUID getId() {
        return id;
    }

    public UUID getEmpresaId() {
        return empresaId;
    }

    public UUID getUsuarioId() {
        return usuarioId;
    }

    public PerfilUsuario getPerfil() {
        return perfil;
    }
}
