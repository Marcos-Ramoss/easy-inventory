package com.easyinventory.importacao.application.command;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.UUID;

@Getter
@AllArgsConstructor
public class ImportarPlanilhaCommand {
    private final UUID inventarioId;
    private final String nomeArquivo;
    private final byte[] conteudo;
    private final UUID usuarioId;
}
