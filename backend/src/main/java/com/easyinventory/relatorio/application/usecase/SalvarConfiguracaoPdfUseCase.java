package com.easyinventory.relatorio.application.usecase;

import com.easyinventory.cliente.application.validator.ValidatorCliente;
import com.easyinventory.relatorio.application.command.SalvarConfiguracaoPdfCommand;
import com.easyinventory.relatorio.domain.model.ConfiguracaoPdfCliente;
import com.easyinventory.relatorio.infrastructure.repository.ConfiguracaoPdfClienteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SalvarConfiguracaoPdfUseCase {

    private final ValidatorCliente validatorCliente;
    private final ConfiguracaoPdfClienteRepository repository;

    public SalvarConfiguracaoPdfUseCase(
            ValidatorCliente validatorCliente,
            ConfiguracaoPdfClienteRepository repository
    ) {
        this.validatorCliente = validatorCliente;
        this.repository = repository;
    }

    @Transactional
    public ConfiguracaoPdfCliente executar(SalvarConfiguracaoPdfCommand command) {
        validatorCliente.validarAcessoCliente(command.getClienteId(), command.getUsuarioId());

        ConfiguracaoPdfCliente config = repository.findByClienteId(command.getClienteId())
                .orElseGet(() -> ConfiguracaoPdfCliente.padrao(command.getClienteId()));

        config.atualizar(
                command.getCorPrimaria(),
                command.getTituloRelatorio(),
                command.getSubtituloRelatorio(),
                command.getTextoRodape(),
                command.getAssinatura1Label(),
                command.getAssinatura2Label(),
                command.isExibirDivergencias(),
                command.getLogoBase64(),
                command.getUsuarioId()
        );

        return repository.save(config);
    }
}
