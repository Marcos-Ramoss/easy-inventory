package com.easyinventory.cliente.application.usecase;

import com.easyinventory.auth.domain.model.Usuario;
import com.easyinventory.auth.infrastructure.repository.UsuarioRepository;
import com.easyinventory.cliente.application.validator.ValidatorCliente;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ListarUsuariosClienteUseCase {

    private final ValidatorCliente validatorCliente;
    private final UsuarioRepository usuarioRepository;

    public ListarUsuariosClienteUseCase(
            ValidatorCliente validatorCliente,
            UsuarioRepository usuarioRepository
    ) {
        this.validatorCliente = validatorCliente;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public List<Usuario> executar(UUID clienteId, UUID solicitanteId) {
        validatorCliente.validarAcessoCliente(clienteId, solicitanteId);
        return usuarioRepository.findByClienteIdOrderByNomeAsc(clienteId);
    }
}
