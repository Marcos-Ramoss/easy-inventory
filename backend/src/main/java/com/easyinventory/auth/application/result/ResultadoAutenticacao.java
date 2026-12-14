package com.easyinventory.auth.application.result;

import com.easyinventory.auth.domain.model.Usuario;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ResultadoAutenticacao {
    private final Usuario usuario;
    private final String token;
    private final long expiraEmMs;
}
