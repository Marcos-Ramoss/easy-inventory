package com.easyinventory.importacao.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LinhaImportacaoPreviewDto {
    private int numeroLinha;
    private String codigoBarras;
    private String sku;
    private String produto;
    private Integer quantidadeEsperada;
    private String local;
    private boolean valida;
    private String erro;
}
