package com.easyinventory.cliente.domain.exception;

import com.easyinventory.shared.domain.exception.DomainException;
import org.springframework.http.HttpStatus;

public class ClienteNaoEncontradoException extends DomainException {

    public ClienteNaoEncontradoException(String message) {
        super(message, "CLIENT_NOT_FOUND", HttpStatus.NOT_FOUND);
    }
}
