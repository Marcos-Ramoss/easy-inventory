package com.easyinventory.inventario.api.dto;

import java.util.UUID;

public record InventarioItemResponse(
        UUID id,
        UUID produtoId,
        UUID localId,
        String descricaoSnapshot,
        Integer quantidadeOriginal,
        Integer quantidadeValidada,
        Short etapaAtual,
        Short etapaValidacao,
        String status
) {}
