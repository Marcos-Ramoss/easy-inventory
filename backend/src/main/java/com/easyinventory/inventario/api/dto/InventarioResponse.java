package com.easyinventory.inventario.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InventarioResponse {
    private UUID id;
    private UUID empresaId;
    private UUID estoqueId;
    private String descricao;
    private LocalDate dataReferencia;
    private String status;
    private long totalItens;
    private OffsetDateTime criadoEm;
    private OffsetDateTime publicadoEm;
}
