package com.easyinventory.inventario.application.command;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.UUID;

@Getter
@AllArgsConstructor
public class ResolverExcecaoCommand {
    private final UUID inventarioId;
    private final UUID itemId;
    private final Integer quantidadeValidada;
    private final String justificativa;
    private final UUID supervisorId;
}
