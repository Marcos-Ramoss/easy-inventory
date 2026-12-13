package com.easyinventory.inventario.api.dto;

import java.util.List;

public record InventarioDetalheResponse(
        InventarioResponse resumo,
        List<InventarioItemResponse> itens
) {}
