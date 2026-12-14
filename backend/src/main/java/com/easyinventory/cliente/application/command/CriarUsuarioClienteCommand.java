package com.easyinventory.cliente.application.command;

import com.easyinventory.auth.domain.model.PerfilUsuario;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.UUID;

@Getter
@AllArgsConstructor
public class CriarUsuarioClienteCommand {
    private final UUID clienteId;
    private final String nome;
    private final String cpf;
    private final String email;
    private final String senha;
    private final PerfilUsuario perfil;
    private final UUID solicitanteId;
}
