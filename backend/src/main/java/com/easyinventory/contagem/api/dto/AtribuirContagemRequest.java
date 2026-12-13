package com.easyinventory.contagem.api.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record AtribuirContagemRequest(
        @NotNull(message = "Usuário operador é obrigatório.")
        UUID usuarioId,

        UUID localId
) {}
