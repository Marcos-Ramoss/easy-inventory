package com.easyinventory.cliente.application.usecase;

import com.easyinventory.auth.infrastructure.repository.UsuarioRepository;
import com.easyinventory.cliente.domain.exception.ClienteComVinculosException;
import com.easyinventory.cliente.domain.exception.ClienteNaoEncontradoException;
import com.easyinventory.cliente.domain.model.Cliente;
import com.easyinventory.cliente.infrastructure.repository.ClienteRepository;
import com.easyinventory.inventario.infrastructure.repository.InventarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class ExcluirClienteUseCase {

    private final ClienteRepository clienteRepository;
    private final UsuarioRepository usuarioRepository;
    private final InventarioRepository inventarioRepository;

    public ExcluirClienteUseCase(
            ClienteRepository clienteRepository,
            UsuarioRepository usuarioRepository,
            InventarioRepository inventarioRepository
    ) {
        this.clienteRepository = clienteRepository;
        this.usuarioRepository = usuarioRepository;
        this.inventarioRepository = inventarioRepository;
    }

    @Transactional
    public void executar(UUID clienteId) {
        Cliente cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() -> new ClienteNaoEncontradoException("Cliente não encontrado."));

        boolean possuiUsuarios = !usuarioRepository.findByClienteIdOrderByNomeAsc(clienteId).isEmpty();
        boolean possuiInventarios = !inventarioRepository.findByClienteIdOrderByCriadoEmDesc(clienteId).isEmpty();
        if (possuiUsuarios || possuiInventarios) {
            throw new ClienteComVinculosException(
                    "Não é possível excluir cliente com usuários ou inventários vinculados. Altere o status para INATIVO."
            );
        }

        clienteRepository.delete(cliente);
    }
}
