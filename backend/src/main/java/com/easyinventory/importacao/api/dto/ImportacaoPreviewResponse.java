package com.easyinventory.importacao.api.dto;

import java.util.List;
import java.util.UUID;

public record ImportacaoPreviewResponse(
        UUID inventarioId,
        String nomeArquivo,
        String hashArquivo,
        int totalLinhas,
        int linhasValidas,
        int linhasComErro,
        List<LinhaImportacaoPreviewDto> linhas
) {}
