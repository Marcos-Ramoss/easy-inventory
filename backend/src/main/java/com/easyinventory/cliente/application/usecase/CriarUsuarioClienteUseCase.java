package com.easyinventory.cliente.application.usecase;

import com.easyinventory.auth.domain.model.Usuario;
import com.easyinventory.auth.infrastructure.repository.UsuarioRepository;
import com.easyinventory.cliente.application.command.CriarUsuarioClienteCommand;
import com.easyinventory.cliente.application.validator.ValidatorCliente;
import com.easyinventory.cliente.domain.exception.UsuarioJaCadastradoException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.UUID;

@Service
public class CriarUsuarioClienteUseCase {

    private static final String STATUS_ATIVO = "ATIVO";

    private final ValidatorCliente validatorCliente;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public CriarUsuarioClienteUseCase(
            ValidatorCliente validatorCliente,
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.validatorCliente = validatorCliente;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Usuario executar(CriarUsuarioClienteCommand command) {
        validatorCliente.validarAcessoCliente(command.getClienteId(), command.getSolicitanteId());

        String emailNormalizado = command.getEmail().trim().toLowerCase();
        if (usuarioRepository.findByEmailIgnoreCase(emailNormalizado).isPresent()) {
            throw new UsuarioJaCadastradoException("Já existe um usuário cadastrado com este e-mail.");
        }

        return usuarioRepository.save(new Usuario(
                UUID.randomUUID(),
                command.getClienteId(),
                command.getCpf(),
                command.getNome(),
                emailNormalizado,
                passwordEncoder.encode(command.getSenha()),
                command.getPerfil(),
                STATUS_ATIVO,
                OffsetDateTime.now(),
                command.getSolicitanteId(),
                null,
                null
        ));
    }
}
