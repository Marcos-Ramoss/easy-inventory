package com.easyinventory.contagem.api.dto;

import com.easyinventory.contagem.domain.model.TipoMovimentoContagem;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegistrarMovimentoRequest {

    @NotNull(message = "eventoClienteId é obrigatório para garantir idempotência.")
    private UUID eventoClienteId;

    @NotNull(message = "contagemId é obrigatório.")
    private UUID contagemId;

    @NotNull(message = "Tipo do movimento é obrigatório.")
    private TipoMovimentoContagem tipo;

    @NotNull(message = "quantidadeDelta é obrigatória.")
    private Integer quantidadeDelta;

    @Size(max = 255, message = "Observação deve ter no máximo 255 caracteres.")
    private String observacao;
}
