package com.easyinventory.cliente.application.command;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class CriarClienteCommand {
    private final String nome;
    private final String cnpj;
}
