package com.easyinventory.importacao.api.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record ImportacaoConfirmacaoResponse(
        UUID importacaoId,
        UUID inventarioId,
        int totalItensImportados,
        String hashArquivo,
        OffsetDateTime criadoEm
) {}
