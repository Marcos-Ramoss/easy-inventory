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

    @NotNull(message = "Cliente é obrigatório.")
    private UUID clienteId;

    @NotBlank(message = "Descrição é obrigatória.")
    @Size(max = 200, message = "Descrição deve ter no máximo 200 caracteres.")
    private String descricao;

    @NotNull(message = "Data é obrigatória.")
    private LocalDate data;
}
