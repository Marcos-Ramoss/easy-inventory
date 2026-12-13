package com.easyinventory.auth.application.validator;

import com.easyinventory.auth.domain.exception.CredenciaisInvalidasException;
import com.easyinventory.auth.domain.model.Usuario;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class ValidatorAuth {

    private final PasswordEncoder passwordEncoder;

    public ValidatorAuth(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    public void validarAutenticacao(Usuario usuario, String senhaInformada) {
        if (!usuario.isAtivo()) {
            throw new CredenciaisInvalidasException("Usuário inativo ou bloqueado.");
        }
        if (!passwordEncoder.matches(senhaInformada, usuario.getSenhaHash())) {
            throw new CredenciaisInvalidasException("E-mail ou senha inválidos.");
        }
    }
}
