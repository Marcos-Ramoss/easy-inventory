package com.easyinventory.auth.application.usecase;

import com.easyinventory.auth.application.command.AutenticarUsuarioCommand;
import com.easyinventory.auth.application.result.ResultadoAutenticacao;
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

    public AutenticarUsuarioUseCase(
            UsuarioRepository usuarioRepository,
            ValidatorAuth validatorAuth,
            JwtService jwtService
    ) {
        this.usuarioRepository = usuarioRepository;
        this.validatorAuth = validatorAuth;
        this.jwtService = jwtService;
    }

    @Transactional(readOnly = true)
    public ResultadoAutenticacao executar(AutenticarUsuarioCommand command) {
        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(command.getEmail().trim())
                .orElseThrow(() -> new CredenciaisInvalidasException("E-mail ou senha inválidos."));

        validatorAuth.validarAutenticacao(usuario, command.getSenha());
        String token = jwtService.gerarToken(usuario);
        return new ResultadoAutenticacao(usuario, token, jwtService.getExpirationMs());
    }
}
