package com.easyinventory.empresa.domain.exception;

import com.easyinventory.shared.domain.exception.DomainException;
import org.springframework.http.HttpStatus;

public class EmpresaNaoEncontradaException extends DomainException {

    public EmpresaNaoEncontradaException(String message) {
        super(message, "COMPANY_NOT_FOUND", HttpStatus.NOT_FOUND);
    }
}
