package com.easyinventory.auth.application.usecase;

import com.easyinventory.auth.api.dto.LoginRequest;
import com.easyinventory.auth.api.dto.LoginResponse;
import com.easyinventory.auth.application.mapper.UsuarioMapper;
import com.easyinventory.auth.application.validator.ValidatorAuth;
import com.easyinventory.auth.domain.exception.CredenciaisInvalidasException;
import com.easyinventory.auth.domain.model.Usuario;
import com.easyinventory.auth.infrastructure.repository.UsuarioRepository;
import com.easyinventory.auth.infrastructure.security.JwtService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AutenticarUsuarioUseCase {

    private final UsuarioRepository usuarioRepository;
    private final ValidatorAuth validatorAuth;
    private final JwtService jwtService;
    private final UsuarioMapper usuarioMapper;

    public AutenticarUsuarioUseCase(
            UsuarioRepository usuarioRepository,
            ValidatorAuth validatorAuth,
            JwtService jwtService,
            UsuarioMapper usuarioMapper
    ) {
        this.usuarioRepository = usuarioRepository;
        this.validatorAuth = validatorAuth;
        this.jwtService = jwtService;
        this.usuarioMapper = usuarioMapper;
    }

    @Transactional(readOnly = true)
    public LoginResponse executar(LoginRequest request) {
        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(request.getEmail().trim())
                .orElseThrow(() -> new CredenciaisInvalidasException("E-mail ou senha inválidos."));

        validatorAuth.validarAutenticacao(usuario, request.getSenha());
        String token = jwtService.gerarToken(usuario);
        return usuarioMapper.toLoginResponse(usuario, token, jwtService.getExpirationMs());
    }
}
