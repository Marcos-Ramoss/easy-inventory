package com.easyinventory.cliente.application.usecase;

import com.easyinventory.cliente.application.command.CriarClienteCommand;
import com.easyinventory.cliente.domain.model.Cliente;
import com.easyinventory.cliente.infrastructure.repository.ClienteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.UUID;

@Service
public class CriarClienteUseCase {

    private static final String STATUS_ATIVO = "ATIVO";

    private final ClienteRepository clienteRepository;

    public CriarClienteUseCase(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    @Transactional
    public Cliente executar(CriarClienteCommand command) {
        return clienteRepository.save(new Cliente(
                UUID.randomUUID(),
                command.getNome(),
                command.getCnpj(),
                STATUS_ATIVO,
                OffsetDateTime.now()
        ));
    }
}
