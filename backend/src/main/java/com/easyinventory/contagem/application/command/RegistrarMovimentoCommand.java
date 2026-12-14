package com.easyinventory.contagem.application.command;

import com.easyinventory.contagem.domain.model.TipoMovimentoContagem;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.UUID;

@Getter
@AllArgsConstructor
public class RegistrarMovimentoCommand {
    private final UUID rodadaId;
    private final UUID contagemId;
    private final TipoMovimentoContagem tipo;
    private final int quantidadeInformada;
    private final UUID eventoClienteId;
    private final String observacao;
    private final UUID usuarioId;
}
