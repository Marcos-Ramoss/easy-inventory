package com.easyinventory.cliente.application.command;

import com.easyinventory.auth.domain.model.PerfilUsuario;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.UUID;

@Getter
@AllArgsConstructor
public class AtualizarUsuarioClienteCommand {
    private final UUID clienteId;
    private final UUID usuarioId;
    private final String nome;
    private final String cpf;
    private final PerfilUsuario perfil;
    private final String status;
    private final String novaSenha;
    private final UUID solicitanteId;
}
