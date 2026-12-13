package com.easyinventory.contagem.api.dto;

import com.easyinventory.contagem.domain.model.OrigemMovimentoContagem;
import com.easyinventory.contagem.domain.model.TipoMovimentoContagem;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record RegistrarMovimentoRequest(
        @NotNull(message = "eventoClienteId é obrigatório para garantir idempotência.")
        UUID eventoClienteId,

        @NotNull(message = "contagemItemId é obrigatório.")
        UUID contagemItemId,

        @NotNull(message = "Tipo do movimento é obrigatório.")
        TipoMovimentoContagem tipo,

        @NotNull(message = "quantidadeDelta é obrigatória.")
        Integer quantidadeDelta,

        @NotNull(message = "Origem da leitura é obrigatória.")
        OrigemMovimentoContagem origem,

        @Size(max = 255, message = "Motivo deve ter no máximo 255 caracteres.")
        String motivo
) {}
