package com.easyinventory.inventario.application.result;

import com.easyinventory.inventario.domain.model.Inventario;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class InventarioComTotalResult {
    private final Inventario inventario;
    private final long totalItens;
}
