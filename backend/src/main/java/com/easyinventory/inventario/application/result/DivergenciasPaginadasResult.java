package com.easyinventory.inventario.application.result;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class DivergenciasPaginadasResult {

    private final List<DivergenciaItemResult> itens;
    private final long totalElementos;
    private final long totalProdutos;
    private final long totalSemDivergencia;
    private final long totalComDivergencia;
    private final List<String> operadores;
    private final int page;
    private final int size;
    private final int totalPaginas;
}
