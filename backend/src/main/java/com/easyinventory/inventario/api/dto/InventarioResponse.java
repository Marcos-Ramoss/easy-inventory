package com.easyinventory.inventario.api.dto;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record InventarioResponse(
        UUID id,
        UUID empresaId,
        UUID estoqueId,
        String descricao,
        LocalDate dataReferencia,
        String status,
        long totalItens,
        OffsetDateTime criadoEm,
        OffsetDateTime publicadoEm
) {}
