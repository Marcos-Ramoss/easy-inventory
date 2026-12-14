package com.easyinventory.contagem.domain.exception;

import com.easyinventory.shared.domain.exception.DomainException;
import org.springframework.http.HttpStatus;

public class OperadorRepetidoNaRecontagemException extends DomainException {

    public OperadorRepetidoNaRecontagemException(String message) {
        super(message, "OPERADOR_REPETIDO_RECONTAGEM", HttpStatus.UNPROCESSABLE_ENTITY);
    }
}
