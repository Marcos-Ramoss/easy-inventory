package com.easyinventory.inventario.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InventarioDetalheResponse {
    private InventarioResponse resumo;
    private List<InventarioItemResponse> itens;
}
