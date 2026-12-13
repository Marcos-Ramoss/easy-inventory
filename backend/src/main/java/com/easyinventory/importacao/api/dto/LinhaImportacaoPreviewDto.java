package com.easyinventory.importacao.api.dto;

public record LinhaImportacaoPreviewDto(
        int numeroLinha,
        String codigoBarras,
        String sku,
        String produto,
        Integer quantidadeEsperada,
        String local,
        boolean valida,
        String erro
) {}
