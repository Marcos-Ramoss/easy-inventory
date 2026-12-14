package com.easyinventory.cliente.domain.exception;

import com.easyinventory.shared.domain.exception.DomainException;
import org.springframework.http.HttpStatus;

public class ClienteComVinculosException extends DomainException {

    public ClienteComVinculosException(String message) {
        super(message, "CLIENTE_COM_VINCULOS", HttpStatus.CONFLICT);
    }
}
