package com.easyinventory.importacao.domain.exception;

import com.easyinventory.shared.domain.exception.DomainException;
import org.springframework.http.HttpStatus;

public class PlanilhaInvalidaException extends DomainException {

    public PlanilhaInvalidaException(String message) {
        super(message, "INVALID_SPREADSHEET", HttpStatus.BAD_REQUEST);
    }
}
