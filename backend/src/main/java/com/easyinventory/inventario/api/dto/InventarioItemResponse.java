package com.easyinventory.inventario.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InventarioItemResponse {
    private UUID id;
    private UUID produtoId;
    private UUID localId;
    private String descricaoSnapshot;
    private Integer quantidadeOriginal;
    private Integer quantidadeValidada;
    private Short etapaAtual;
    private Short etapaValidacao;
    private String status;
}
