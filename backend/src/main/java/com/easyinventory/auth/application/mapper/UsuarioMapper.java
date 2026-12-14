package com.easyinventory.auth.application.mapper;

import com.easyinventory.auth.api.dto.LoginRequest;
import com.easyinventory.auth.api.dto.LoginResponse;
import com.easyinventory.auth.api.dto.UsuarioResumoResponse;
import com.easyinventory.auth.application.command.AutenticarUsuarioCommand;
import com.easyinventory.auth.application.result.ResultadoAutenticacao;
import com.easyinventory.auth.domain.model.Usuario;
import org.springframework.stereotype.Component;

@Component
public class UsuarioMapper {

    private static final String TOKEN_TYPE_BEARER = "Bearer";

    public AutenticarUsuarioCommand toCommand(LoginRequest request) {
        return new AutenticarUsuarioCommand(request.getEmail().trim(), request.getSenha());
    }

    public UsuarioResumoResponse toResumoResponse(Usuario usuario) {
        return new UsuarioResumoResponse(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getPerfil().name()
        );
    }

    public LoginResponse toLoginResponse(ResultadoAutenticacao resultado) {
        return new LoginResponse(
                resultado.getToken(),
                TOKEN_TYPE_BEARER,
                resultado.getExpiraEmMs(),
                toResumoResponse(resultado.getUsuario())
        );
    }
}
