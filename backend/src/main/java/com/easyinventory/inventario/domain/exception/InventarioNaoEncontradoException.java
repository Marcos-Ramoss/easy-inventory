package com.easyinventory.inventario.domain.exception;

import com.easyinventory.shared.domain.exception.DomainException;
import org.springframework.http.HttpStatus;

public class InventarioNaoEncontradoException extends DomainException {

    public InventarioNaoEncontradoException(String message) {
        super(message, "INVENTORY_NOT_FOUND", HttpStatus.NOT_FOUND);
    }
}
