package com.easyinventory.auth.application.mapper;

import com.easyinventory.auth.api.dto.LoginResponse;
import com.easyinventory.auth.api.dto.UsuarioResumoResponse;
import com.easyinventory.auth.domain.model.Usuario;
import org.springframework.stereotype.Component;

@Component
public class UsuarioMapper {

    private static final String TOKEN_TYPE_BEARER = "Bearer";

    public UsuarioResumoResponse toResumoResponse(Usuario usuario) {
        return new UsuarioResumoResponse(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getPerfil().name()
        );
    }

    public LoginResponse toLoginResponse(Usuario usuario, String token, long expiraEmMs) {
        return new LoginResponse(
                token,
                TOKEN_TYPE_BEARER,
                expiraEmMs,
                toResumoResponse(usuario)
        );
    }
}
