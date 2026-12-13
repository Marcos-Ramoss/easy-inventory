package com.easyinventory.contagem.domain.exception;

import com.easyinventory.shared.domain.exception.DomainException;
import org.springframework.http.HttpStatus;

public class ItemForaDaAtribuicaoException extends DomainException {

    public ItemForaDaAtribuicaoException(String message) {
        super(message, "ITEM_OUT_OF_ASSIGNMENT", HttpStatus.FORBIDDEN);
    }
}
