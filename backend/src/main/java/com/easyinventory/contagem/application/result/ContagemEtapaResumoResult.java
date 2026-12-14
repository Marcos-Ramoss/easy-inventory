package com.easyinventory.contagem.application.result;

import com.easyinventory.contagem.domain.model.ContagemRodada;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ContagemEtapaResumoResult {
    private final ContagemRodada rodada;
    private final int totalItens;
    private final int itensContados;
    private final int itensAtribuidos;
}
