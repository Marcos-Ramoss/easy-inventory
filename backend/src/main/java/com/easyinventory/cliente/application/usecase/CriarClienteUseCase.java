package com.easyinventory.cliente.application.usecase;

import com.easyinventory.cliente.application.command.CriarClienteCommand;
import com.easyinventory.cliente.application.validator.ValidatorCliente;
import com.easyinventory.cliente.domain.model.Cliente;
import com.easyinventory.cliente.domain.vo.Cnpj;
import com.easyinventory.cliente.infrastructure.repository.ClienteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.UUID;

@Service
public class CriarClienteUseCase {

    private static final String STATUS_ATIVO = "ATIVO";

    private final ClienteRepository clienteRepository;
    private final ValidatorCliente validatorCliente;

    public CriarClienteUseCase(ClienteRepository clienteRepository, ValidatorCliente validatorCliente) {
        this.clienteRepository = clienteRepository;
        this.validatorCliente = validatorCliente;
    }

    @Transactional
    public Cliente executar(CriarClienteCommand command) {
        String cnpjNormalizado = Cnpj.normalizarOuNulo(command.getCnpj());
        validatorCliente.validarCnpjUnico(cnpjNormalizado, null);

        return clienteRepository.save(new Cliente(
                UUID.randomUUID(),
                command.getNome(),
                cnpjNormalizado,
                STATUS_ATIVO,
                OffsetDateTime.now()
        ));
    }
}
