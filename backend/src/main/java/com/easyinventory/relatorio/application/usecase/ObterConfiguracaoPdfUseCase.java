package com.easyinventory.relatorio.application.usecase;

import com.easyinventory.cliente.application.validator.ValidatorCliente;
import com.easyinventory.relatorio.domain.model.ConfiguracaoPdfCliente;
import com.easyinventory.relatorio.infrastructure.repository.ConfiguracaoPdfClienteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class ObterConfiguracaoPdfUseCase {

    private final ValidatorCliente validatorCliente;
    private final ConfiguracaoPdfClienteRepository repository;

    public ObterConfiguracaoPdfUseCase(
            ValidatorCliente validatorCliente,
            ConfiguracaoPdfClienteRepository repository
    ) {
        this.validatorCliente = validatorCliente;
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public ConfiguracaoPdfCliente executar(UUID clienteId, UUID usuarioId) {
        validatorCliente.validarAcessoCliente(clienteId, usuarioId);
        return repository.findByClienteId(clienteId)
                .orElseGet(() -> ConfiguracaoPdfCliente.padrao(clienteId));
    }
}
