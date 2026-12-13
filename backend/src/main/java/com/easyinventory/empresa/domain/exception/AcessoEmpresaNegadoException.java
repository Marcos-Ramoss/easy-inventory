package com.easyinventory.empresa.domain.exception;

import com.easyinventory.shared.domain.exception.DomainException;
import org.springframework.http.HttpStatus;

public class AcessoEmpresaNegadoException extends DomainException {

    public AcessoEmpresaNegadoException(String message) {
        super(message, "COMPANY_ACCESS_DENIED", HttpStatus.FORBIDDEN);
    }
}
