package com.easyinventory.importacao.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ImportacaoPreviewResponse {
    private UUID inventarioId;
    private String nomeArquivo;
    private String hashArquivo;
    private int totalLinhas;
    private int linhasValidas;
    private int linhasComErro;
    private List<LinhaImportacaoPreviewDto> linhas;
}
