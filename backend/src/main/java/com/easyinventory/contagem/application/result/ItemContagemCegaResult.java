package com.easyinventory.contagem.application.result;

import com.easyinventory.contagem.domain.model.Contagem;
import com.easyinventory.inventario.domain.model.ItemInventario;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ItemContagemCegaResult {
    private final Contagem contagem;
    private final ItemInventario item;
    private final boolean disponivel;
}
