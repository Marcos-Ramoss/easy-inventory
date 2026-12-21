package com.easyinventory.cliente.application.validator;

import com.easyinventory.auth.domain.model.PerfilUsuario;
import com.easyinventory.auth.domain.model.Usuario;
import com.easyinventory.auth.infrastructure.repository.UsuarioRepository;
import com.easyinventory.cliente.domain.exception.AcessoClienteNegadoException;
import com.easyinventory.cliente.domain.exception.ClienteComVinculosException;
import com.easyinventory.cliente.domain.exception.ClienteNaoEncontradoException;
import com.easyinventory.cliente.domain.exception.CnpjJaCadastradoException;
import com.easyinventory.cliente.domain.exception.UsuarioJaCadastradoException;
import com.easyinventory.cliente.infrastructure.repository.ClienteRepository;
import com.easyinventory.inventario.infrastructure.repository.InventarioRepository;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class ValidatorCliente {

    private final ClienteRepository clienteRepository;
    private final UsuarioRepository usuarioRepository;
    private final InventarioRepository inventarioRepository;

    public ValidatorCliente(
            ClienteRepository clienteRepository,
            UsuarioRepository usuarioRepository,
            InventarioRepository inventarioRepository
    ) {
        this.clienteRepository = clienteRepository;
        this.usuarioRepository = usuarioRepository;
        this.inventarioRepository = inventarioRepository;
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
        if (!usuario.isAtivo()) {
            throw new AcessoClienteNegadoException("Usuário selecionado está inativo.");
        }
        if (!clienteId.equals(usuario.getClienteId()) && usuario.getPerfil() != PerfilUsuario.ADMIN) {
            throw new AcessoClienteNegadoException("Usuário selecionado não pertence a este cliente.");
        }
    }

    public Usuario validarUsuarioDoClienteParaEdicao(UUID clienteId, UUID usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new AcessoClienteNegadoException("Usuário não encontrado."));
        if (!clienteId.equals(usuario.getClienteId())) {
            throw new AcessoClienteNegadoException("Usuário selecionado não pertence a este cliente.");
        }
        return usuario;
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

    public void validarEmailDisponivel(String emailNormalizado) {
        if (usuarioRepository.findByEmailIgnoreCase(emailNormalizado).isPresent()) {
            throw new UsuarioJaCadastradoException("Já existe um usuário cadastrado com este e-mail.");
        }
    }

    public void validarExclusaoSemVinculos(UUID clienteId) {
        boolean possuiUsuarios = !usuarioRepository.findByClienteIdOrderByNomeAsc(clienteId).isEmpty();
        boolean possuiInventarios = !inventarioRepository.findByClienteIdOrderByCriadoEmDesc(clienteId).isEmpty();
        if (possuiUsuarios || possuiInventarios) {
            throw new ClienteComVinculosException(
                    "Não é possível excluir cliente com usuários ou inventários vinculados. Altere o status para INATIVO."
            );
        }
    }
}
