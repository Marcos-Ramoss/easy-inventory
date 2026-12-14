package com.easyinventory.inventario.application.result;

import com.easyinventory.inventario.domain.model.ItemInventario;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class DivergenciaItemResult {
    private final ItemInventario item;
    private final Integer rodada1;
    private final String operador1;
    private final Integer rodada2;
    private final String operador2;
    private final Integer rodada3;
    private final String operador3;
    private final Integer diferenca;
}
