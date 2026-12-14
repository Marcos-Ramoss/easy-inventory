package com.easyinventory.cliente.domain.exception;

import com.easyinventory.shared.domain.exception.DomainException;
import org.springframework.http.HttpStatus;

public class CnpjJaCadastradoException extends DomainException {

    public CnpjJaCadastradoException(String message) {
        super(message, "CNPJ_JA_CADASTRADO", HttpStatus.CONFLICT);
    }
}
