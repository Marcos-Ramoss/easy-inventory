package com.easyinventory.cliente.application.usecase;

import com.easyinventory.cliente.application.validator.ValidatorCliente;
import com.easyinventory.cliente.domain.exception.ClienteNaoEncontradoException;
import com.easyinventory.cliente.domain.model.Cliente;
import com.easyinventory.cliente.infrastructure.repository.ClienteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class ExcluirClienteUseCase {

    private final ClienteRepository clienteRepository;
    private final ValidatorCliente validatorCliente;

    public ExcluirClienteUseCase(ClienteRepository clienteRepository, ValidatorCliente validatorCliente) {
        this.clienteRepository = clienteRepository;
        this.validatorCliente = validatorCliente;
    }

    @Transactional
    public void executar(UUID clienteId) {
        Cliente cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() -> new ClienteNaoEncontradoException("Cliente não encontrado."));
        validatorCliente.validarExclusaoSemVinculos(clienteId);
        clienteRepository.delete(cliente);
    }
}
