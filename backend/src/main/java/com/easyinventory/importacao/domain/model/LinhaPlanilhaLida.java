package com.easyinventory.importacao.domain.model;

public record LinhaPlanilhaLida(
        int numeroLinha,
        String codigoBarras,
        String sku,
        String produto,
        Integer quantidadeEsperada,
        String local,
        String erro
) {
    public boolean isValida() {
        return erro == null;
    }
}
