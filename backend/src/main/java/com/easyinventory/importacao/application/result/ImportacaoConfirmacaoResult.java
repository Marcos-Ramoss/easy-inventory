package com.easyinventory.importacao.application.result;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@AllArgsConstructor
public class ImportacaoConfirmacaoResult {
    private final UUID inventarioId;
    private final int totalItensImportados;
    private final String hashArquivo;
    private final OffsetDateTime importadoEm;
}
