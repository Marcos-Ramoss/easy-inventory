package com.easyinventory.contagem.application.result;

import com.easyinventory.contagem.domain.model.ContagemOperador;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AtribuicaoResult {
    private final ContagemOperador operador;
    private final int totalItensAtribuidos;
}
