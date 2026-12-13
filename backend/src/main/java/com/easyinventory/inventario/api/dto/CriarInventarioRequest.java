package com.easyinventory.inventario.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CriarInventarioRequest {

    @NotNull(message = "Empresa é obrigatória.")
    private UUID empresaId;

    @NotNull(message = "Estoque é obrigatório.")
    private UUID estoqueId;

    @NotBlank(message = "Descrição é obrigatória.")
    @Size(max = 200, message = "Descrição deve ter no máximo 200 caracteres.")
    private String descricao;

    @NotNull(message = "Data de referência é obrigatória.")
    private LocalDate dataReferencia;
}
