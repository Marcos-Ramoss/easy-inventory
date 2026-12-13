package com.easyinventory.contagem.api.dto;

import java.util.UUID;

public record MovimentoContagemResponse(
        UUID movimentoId,
        UUID contagemItemId,
        UUID eventoClienteId,
        Integer quantidadeAnterior,
        int quantidadeNova,
        String statusItem,
        boolean idempotenteRepetido
) {}
