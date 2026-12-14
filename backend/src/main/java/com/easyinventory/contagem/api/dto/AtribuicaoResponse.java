package com.easyinventory.contagem.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AtribuicaoResponse {
    private UUID operadorRodadaId;
    private UUID rodadaId;
    private UUID usuarioId;
    private int totalItensAtribuidos;
}
