package com.easyinventory.empresa.domain.exception;

import com.easyinventory.shared.domain.exception.DomainException;
import org.springframework.http.HttpStatus;

public class UsuarioJaCadastradoException extends DomainException {

    public UsuarioJaCadastradoException(String message) {
        super(message, "USER_ALREADY_EXISTS", HttpStatus.CONFLICT);
    }
}
