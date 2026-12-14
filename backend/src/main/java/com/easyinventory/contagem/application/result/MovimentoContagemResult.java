package com.easyinventory.contagem.application.result;

import com.easyinventory.contagem.domain.model.Contagem;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.UUID;

@Getter
@AllArgsConstructor
public class MovimentoContagemResult {
    private final Contagem contagem;
    private final UUID eventoClienteId;
    private final Integer quantidadeAnterior;
    private final boolean idempotenteRepetido;
}
