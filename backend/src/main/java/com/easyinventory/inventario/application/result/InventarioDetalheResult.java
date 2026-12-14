package com.easyinventory.inventario.application.result;

import com.easyinventory.inventario.domain.model.Inventario;
import com.easyinventory.inventario.domain.model.ItemInventario;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class InventarioDetalheResult {
    private final Inventario inventario;
    private final List<ItemInventario> itens;
}
