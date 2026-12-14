package com.easyinventory.contagem.application.result;

import com.easyinventory.contagem.domain.model.ContagemOperador;
import com.easyinventory.contagem.domain.model.ContagemRodada;
import com.easyinventory.inventario.domain.model.Inventario;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class MinhaContagemResult {
    private final ContagemRodada rodada;
    private final ContagemOperador operador;
    private final Inventario inventario;
    private final long totalItens;
    private final long itensContados;
}
