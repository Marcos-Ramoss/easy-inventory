package com.easyinventory.inventario.application.command;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@AllArgsConstructor
public class CriarInventarioCommand {
    private final UUID clienteId;
    private final String descricao;
    private final LocalDate data;
    private final UUID usuarioId;
}
