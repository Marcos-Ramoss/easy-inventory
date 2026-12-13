package com.easyinventory.contagem.domain.exception;

import com.easyinventory.shared.domain.exception.DomainException;
import org.springframework.http.HttpStatus;

public class ItensPendentesContagemException extends DomainException {

    public ItensPendentesContagemException(String message) {
        super(message, "PENDING_COUNT_ITEMS", HttpStatus.UNPROCESSABLE_ENTITY);
    }
}
