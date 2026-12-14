package com.easyinventory.relatorio.application.result;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.UUID;

@Getter
@AllArgsConstructor
public class ItemDashboardResumoResult {
    private final UUID inventarioId;
    private final String inventarioDescricao;
    private final String nome;
    private final String endereco;
    private final String status;
}
