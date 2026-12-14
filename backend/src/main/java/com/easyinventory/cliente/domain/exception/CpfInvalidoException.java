package com.easyinventory.cliente.domain.exception;

import com.easyinventory.shared.domain.exception.DomainException;
import org.springframework.http.HttpStatus;

public class CpfInvalidoException extends DomainException {

    public CpfInvalidoException(String message) {
        super(message, "CPF_INVALIDO", HttpStatus.BAD_REQUEST);
    }
}
