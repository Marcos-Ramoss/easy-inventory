package com.easyinventory.importacao.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LinhaImportacaoPreviewDto {
    private int linha;
    private String codigo;
    private String sku;
    private String nome;
    private Integer quantidadeSistema;
    private String unidadeMedida;
    private String endereco;
    private boolean valida;
    private String erro;
}
