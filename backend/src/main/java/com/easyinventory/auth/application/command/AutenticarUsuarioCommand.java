package com.easyinventory.auth.application.command;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AutenticarUsuarioCommand {
    private final String email;
    private final String senha;
}
