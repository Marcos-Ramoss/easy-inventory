package com.easyinventory.contagem.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MovimentoContagemResponse {
    private UUID movimentoId;
    private UUID contagemItemId;
    private UUID eventoClienteId;
    private Integer quantidadeAnterior;
    private int quantidadeNova;
    private String statusItem;
    private boolean idempotenteRepetido;
}
