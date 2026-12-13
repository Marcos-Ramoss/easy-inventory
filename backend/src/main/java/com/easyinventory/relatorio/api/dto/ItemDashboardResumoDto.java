package com.easyinventory.relatorio.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ItemDashboardResumoDto {
    private UUID inventarioId;
    private String inventarioDescricao;
    private String produto;
    private Short etapaAtual;
    private String status;
}
