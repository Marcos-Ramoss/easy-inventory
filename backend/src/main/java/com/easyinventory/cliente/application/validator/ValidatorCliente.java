package com.easyinventory.cliente.application.validator;

import com.easyinventory.auth.domain.model.PerfilUsuario;
import com.easyinventory.auth.domain.model.Usuario;
import com.easyinventory.auth.infrastructure.repository.UsuarioRepository;
import com.easyinventory.cliente.domain.exception.AcessoClienteNegadoException;
import com.easyinventory.cliente.domain.exception.ClienteNaoEncontradoException;
import com.easyinventory.cliente.domain.exception.CnpjJaCadastradoException;
import com.easyinventory.cliente.infrastructure.repository.ClienteRepository;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class ValidatorCliente {

    private final ClienteRepository clienteRepository;
    private final UsuarioRepository usuarioRepository;

    public ValidatorCliente(ClienteRepository clienteRepository, UsuarioRepository usuarioRepository) {
        this.clienteRepository = clienteRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public void validarAcessoCliente(UUID clienteId, UUID usuarioId) {
        if (!clienteRepository.existsById(clienteId)) {
            throw new ClienteNaoEncontradoException("Cliente não encontrado.");
        }
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new AcessoClienteNegadoException("Usuário não encontrado."));

        if (usuario.getPerfil() != PerfilUsuario.ADMIN && !clienteId.equals(usuario.getClienteId())) {
            throw new AcessoClienteNegadoException("Usuário não possui acesso ao cliente informado.");
        }
    }

    public void validarUsuarioPertenceAoCliente(UUID clienteId, UUID usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new AcessoClienteNegadoException("Usuário não encontrado."));
        if (!clienteId.equals(usuario.getClienteId()) && usuario.getPerfil() != PerfilUsuario.ADMIN) {
            throw new AcessoClienteNegadoException("Usuário selecionado não pertence a este cliente.");
        }
    }

    public void validarCnpjUnico(String cnpjNormalizado, UUID clienteIdIgnorado) {
        if (cnpjNormalizado == null || cnpjNormalizado.isBlank()) {
            return;
        }
        boolean jaExiste = clienteIdIgnorado == null
                ? clienteRepository.existsByCnpj(cnpjNormalizado)
                : clienteRepository.existsByCnpjAndIdNot(cnpjNormalizado, clienteIdIgnorado);
        if (jaExiste) {
            throw new CnpjJaCadastradoException("Já existe um cliente cadastrado com este CNPJ.");
        }
    }
}
