package com.easyinventory.importacao.application.result;

import com.easyinventory.importacao.domain.model.LinhaPlanilhaLida;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;
import java.util.UUID;

@Getter
@AllArgsConstructor
public class ImportacaoPreviewResult {
    private final UUID inventarioId;
    private final String nomeArquivo;
    private final String hashArquivo;
    private final List<LinhaPlanilhaLida> linhas;
}
