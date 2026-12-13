package com.easyinventory.importacao.domain.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LinhaPlanilhaLida {
    private int numeroLinha;
    private String codigoBarras;
    private String sku;
    private String produto;
    private Integer quantidadeEsperada;
    private String local;
    private String erro;

    public boolean isValida() {
        return erro == null;
    }
}
