package com.easyinventory.importacao.domain.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LinhaPlanilhaLida {
    private int linha;
    private String codigo;
    private String sku;
    private String nome;
    private Integer quantidadeSistema;
    private String unidadeMedida;
    private String endereco;
    private String erro;

    public boolean isValida() {
        return erro == null;
    }
}
