package com.easyinventory.contagem.api.dto;

import com.easyinventory.contagem.domain.model.OrigemMovimentoContagem;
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

    @NotNull(message = "contagemItemId é obrigatório.")
    private UUID contagemItemId;

    @NotNull(message = "Tipo do movimento é obrigatório.")
    private TipoMovimentoContagem tipo;

    @NotNull(message = "quantidadeDelta é obrigatória.")
    private Integer quantidadeDelta;

    @NotNull(message = "Origem da leitura é obrigatória.")
    private OrigemMovimentoContagem origem;

    @Size(max = 255, message = "Motivo deve ter no máximo 255 caracteres.")
    private String motivo;
}
