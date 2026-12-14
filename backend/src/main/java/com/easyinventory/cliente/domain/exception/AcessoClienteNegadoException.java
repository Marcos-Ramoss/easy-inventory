package com.easyinventory.cliente.domain.exception;

import com.easyinventory.shared.domain.exception.DomainException;
import org.springframework.http.HttpStatus;

public class AcessoClienteNegadoException extends DomainException {

    public AcessoClienteNegadoException(String message) {
        super(message, "CLIENT_ACCESS_DENIED", HttpStatus.FORBIDDEN);
    }
}
