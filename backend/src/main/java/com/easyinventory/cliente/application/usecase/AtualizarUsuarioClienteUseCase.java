package com.easyinventory.cliente.application.usecase;

import com.easyinventory.auth.domain.model.Usuario;
import com.easyinventory.auth.infrastructure.repository.UsuarioRepository;
import com.easyinventory.cliente.application.command.AtualizarUsuarioClienteCommand;
import com.easyinventory.cliente.application.validator.ValidatorCliente;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AtualizarUsuarioClienteUseCase {

    private final ValidatorCliente validatorCliente;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public AtualizarUsuarioClienteUseCase(
            ValidatorCliente validatorCliente,
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.validatorCliente = validatorCliente;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Usuario executar(AtualizarUsuarioClienteCommand command) {
        validatorCliente.validarAcessoCliente(command.getClienteId(), command.getSolicitanteId());
        Usuario usuario = validatorCliente.validarUsuarioDoClienteParaEdicao(
                command.getClienteId(),
                command.getUsuarioId()
        );

        String novaSenhaHash = null;
        if (command.getNovaSenha() != null && !command.getNovaSenha().isBlank()) {
            if (command.getNovaSenha().trim().length() < 6) {
                throw new IllegalArgumentException("A nova senha deve ter pelo menos 6 caracteres.");
            }
            novaSenhaHash = passwordEncoder.encode(command.getNovaSenha());
        }

        usuario.atualizarDados(
                command.getNome(),
                command.getCpf(),
                command.getPerfil(),
                command.getStatus(),
                novaSenhaHash,
                command.getSolicitanteId()
        );
        return usuarioRepository.save(usuario);
    }
}
