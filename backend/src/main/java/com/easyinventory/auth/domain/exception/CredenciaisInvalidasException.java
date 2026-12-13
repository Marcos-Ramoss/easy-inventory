package com.easyinventory.auth.domain.exception;

import com.easyinventory.shared.domain.exception.DomainException;
import org.springframework.http.HttpStatus;

public class CredenciaisInvalidasException extends DomainException {

    public CredenciaisInvalidasException(String message) {
        super(message, "INVALID_CREDENTIALS", HttpStatus.UNAUTHORIZED);
    }
}
