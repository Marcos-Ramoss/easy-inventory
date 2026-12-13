package com.easyinventory.contagem.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AtribuicaoResponse {
    private UUID id;
    private UUID contagemId;
    private UUID usuarioId;
    private UUID localId;
    private String status;
    private int totalItensAtribuidos;
}
