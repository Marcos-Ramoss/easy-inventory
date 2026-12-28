package com.easyinventory.contagem.domain.exception;

import com.easyinventory.shared.domain.exception.DomainException;
import org.springframework.http.HttpStatus;

public class ItemJaAssumidoException extends DomainException {
    public ItemJaAssumidoException(String message) {
        super("ITEM_JA_ASSUMIDO", message, HttpStatus.CONFLICT);
    }
}
