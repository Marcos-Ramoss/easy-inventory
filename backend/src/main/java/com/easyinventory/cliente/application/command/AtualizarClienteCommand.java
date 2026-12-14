package com.easyinventory.cliente.application.command;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.UUID;

@Getter
@AllArgsConstructor
public class AtualizarClienteCommand {
    private final UUID clienteId;
    private final String nome;
    private final String cnpj;
    private final String status;
}
