package com.easyinventory.cliente.domain.exception;

import com.easyinventory.shared.domain.exception.DomainException;
import org.springframework.http.HttpStatus;

public class CnpjInvalidoException extends DomainException {

    public CnpjInvalidoException(String message) {
        super(message, "CNPJ_INVALIDO", HttpStatus.BAD_REQUEST);
    }
}
