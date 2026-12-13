package com.easyinventory.inventario.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DivergenciaItemResponse {
    private UUID itemId;
    private String descricao;
    private Integer quantidadeOriginal;
    private Integer contagem1;
    private Integer contagem2;
    private Integer contagem3;
    private Integer quantidadeValidada;
    private Integer diferenca;
    private Short etapaAtual;
    private Short etapaValidacao;
    private String status;
}
