package com.easyinventory.contagem.api.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AtribuirMultiplosOperadoresRequest {

    @NotEmpty(message = "Selecione ao menos um usuário para a contagem.")
    private List<UUID> usuarioIds;
}
