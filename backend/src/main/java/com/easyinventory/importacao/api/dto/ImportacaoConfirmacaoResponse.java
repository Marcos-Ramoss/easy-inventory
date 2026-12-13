package com.easyinventory.importacao.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ImportacaoConfirmacaoResponse {
    private UUID importacaoId;
    private UUID inventarioId;
    private int totalItensImportados;
    private String hashArquivo;
    private OffsetDateTime criadoEm;
}
