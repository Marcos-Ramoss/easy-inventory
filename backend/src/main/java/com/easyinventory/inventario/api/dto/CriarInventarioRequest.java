package com.easyinventory.inventario.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.UUID;

public record CriarInventarioRequest(
        @NotNull(message = "Empresa é obrigatória.")
        UUID empresaId,

        @NotNull(message = "Estoque é obrigatório.")
        UUID estoqueId,

        @NotBlank(message = "Descrição é obrigatória.")
        @Size(max = 200, message = "Descrição deve ter no máximo 200 caracteres.")
        String descricao,

        @NotNull(message = "Data de referência é obrigatória.")
        LocalDate dataReferencia
) {}
