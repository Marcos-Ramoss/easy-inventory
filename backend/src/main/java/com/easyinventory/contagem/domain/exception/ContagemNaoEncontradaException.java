package com.easyinventory.contagem.domain.exception;

import com.easyinventory.shared.domain.exception.DomainException;
import org.springframework.http.HttpStatus;

public class ContagemNaoEncontradaException extends DomainException {

    public ContagemNaoEncontradaException(String message) {
        super(message, "COUNT_NOT_FOUND", HttpStatus.NOT_FOUND);
    }
}
