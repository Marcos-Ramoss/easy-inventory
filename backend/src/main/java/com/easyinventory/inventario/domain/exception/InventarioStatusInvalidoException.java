package com.easyinventory.inventario.domain.exception;

import com.easyinventory.shared.domain.exception.DomainException;
import org.springframework.http.HttpStatus;

public class InventarioStatusInvalidoException extends DomainException {

    public InventarioStatusInvalidoException(String message) {
        super(message, "INVENTORY_INVALID_STATUS", HttpStatus.UNPROCESSABLE_ENTITY);
    }
}
