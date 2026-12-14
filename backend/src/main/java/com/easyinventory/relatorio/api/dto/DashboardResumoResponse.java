package com.easyinventory.relatorio.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DashboardResumoResponse {
    private UUID clienteId;
    private int inventariosAtivos;
    private int inventariosFinalizados;
    private int totalItensPrevistos;
    private int itensValidados;
    private int itensPendentes;
    private int totalFaltas;
    private int totalSobras;
    private int progressoPercentual;
    private int acuracidadePercentual;
    private List<ItemDashboardResumoDto> itensRecentes;
}
