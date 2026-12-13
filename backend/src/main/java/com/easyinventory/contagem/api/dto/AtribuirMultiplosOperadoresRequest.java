package com.easyinventory.contagem.api.dto;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;
import java.util.UUID;

public record AtribuirMultiplosOperadoresRequest(
        @NotEmpty(message = "Selecione ao menos um usuário para a contagem.")
        List<UUID> usuarioIds
) {}
