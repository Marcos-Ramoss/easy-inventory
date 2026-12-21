package com.easyinventory.inventario.api.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DivergenciasPaginadasResponse {

    private List<DivergenciaItemResponse> itens;
    private long totalElementos;
    private long totalProdutos;
    private long totalSemDivergencia;
    private long totalComDivergencia;
    private List<String> operadores;
    private int page;
    private int size;
    private int totalPaginas;
}
