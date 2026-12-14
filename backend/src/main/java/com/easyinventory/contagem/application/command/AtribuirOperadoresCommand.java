package com.easyinventory.contagem.application.command;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;
import java.util.UUID;

@Getter
@AllArgsConstructor
public class AtribuirOperadoresCommand {
    private final UUID rodadaId;
    private final List<UUID> usuarioIds;
    private final UUID solicitanteId;
}
