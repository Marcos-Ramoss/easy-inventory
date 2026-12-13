package com.easyinventory.contagem.domain.exception;

import com.easyinventory.shared.domain.exception.DomainException;
import org.springframework.http.HttpStatus;

public class QuantidadeInvalidaException extends DomainException {

    public QuantidadeInvalidaException(String message) {
        super(message, "INVALID_QUANTITY", HttpStatus.BAD_REQUEST);
    }
}
