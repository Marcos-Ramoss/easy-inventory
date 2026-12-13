package com.easyinventory.contagem.domain.exception;

import com.easyinventory.shared.domain.exception.DomainException;
import org.springframework.http.HttpStatus;

public class ContagemEtapaFechadaException extends DomainException {

    public ContagemEtapaFechadaException(String message) {
        super(message, "COUNT_STAGE_CLOSED", HttpStatus.CONFLICT);
    }
}
