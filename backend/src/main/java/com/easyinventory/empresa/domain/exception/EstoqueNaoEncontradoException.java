package com.easyinventory.empresa.domain.exception;

import com.easyinventory.shared.domain.exception.DomainException;
import org.springframework.http.HttpStatus;

public class EstoqueNaoEncontradoException extends DomainException {

    public EstoqueNaoEncontradoException(String message) {
        super(message, "WAREHOUSE_NOT_FOUND", HttpStatus.NOT_FOUND);
    }
}
