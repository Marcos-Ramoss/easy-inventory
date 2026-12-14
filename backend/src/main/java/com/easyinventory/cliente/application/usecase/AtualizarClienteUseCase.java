package com.easyinventory.cliente.application.usecase;

import com.easyinventory.cliente.application.command.AtualizarClienteCommand;
import com.easyinventory.cliente.application.validator.ValidatorCliente;
import com.easyinventory.cliente.domain.exception.ClienteNaoEncontradoException;
import com.easyinventory.cliente.domain.model.Cliente;
import com.easyinventory.cliente.domain.vo.Cnpj;
import com.easyinventory.cliente.infrastructure.repository.ClienteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AtualizarClienteUseCase {

    private final ClienteRepository clienteRepository;
    private final ValidatorCliente validatorCliente;

    public AtualizarClienteUseCase(ClienteRepository clienteRepository, ValidatorCliente validatorCliente) {
        this.clienteRepository = clienteRepository;
        this.validatorCliente = validatorCliente;
    }

    @Transactional
    public Cliente executar(AtualizarClienteCommand command) {
        Cliente cliente = clienteRepository.findById(command.getClienteId())
                .orElseThrow(() -> new ClienteNaoEncontradoException("Cliente não encontrado."));
        String cnpjNormalizado = Cnpj.normalizarOuNulo(command.getCnpj());
        validatorCliente.validarCnpjUnico(cnpjNormalizado, cliente.getId());

        cliente.atualizarDados(command.getNome(), cnpjNormalizado, command.getStatus());
        return clienteRepository.save(cliente);
    }
}
