package com.easyinventory.contagem.application.usecase;

import com.easyinventory.contagem.application.command.RegistrarMovimentoCommand;
import com.easyinventory.contagem.application.result.MovimentoContagemResult;
import com.easyinventory.contagem.application.validator.ValidatorContagem;
import com.easyinventory.contagem.domain.exception.ContagemEtapaFechadaException;
import com.easyinventory.contagem.domain.model.Contagem;
import com.easyinventory.contagem.domain.model.ContagemOperador;
import com.easyinventory.contagem.domain.model.ContagemRodada;
import com.easyinventory.contagem.infrastructure.repository.ContagemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;

@Service
public class RegistrarMovimentoContagemUseCase {

    private final ValidatorContagem validatorContagem;
    private final ContagemRepository contagemRepository;

    public RegistrarMovimentoContagemUseCase(
            ValidatorContagem validatorContagem,
            ContagemRepository contagemRepository
    ) {
        this.validatorContagem = validatorContagem;
        this.contagemRepository = contagemRepository;
    }

    @Transactional
    public MovimentoContagemResult executar(RegistrarMovimentoCommand command) {
        ContagemRodada rodada = validatorContagem.validarRodadaAberta(command.getRodadaId());
        ContagemOperador operador = validatorContagem.validarOperadorNaRodada(
                command.getRodadaId(), command.getUsuarioId());
        if (operador.isFinalizada()) {
            throw new ContagemEtapaFechadaException("Você já finalizou sua contagem nesta rodada.");
        }

        Contagem item = validatorContagem.validarItemDoOperador(
                command.getRodadaId(), command.getContagemId(), command.getUsuarioId());
        validatorContagem.validarOperadorDistintoDeRodadasAnteriores(
                rodada, item.getItemInventarioId(), command.getUsuarioId());

        if (command.getEventoClienteId().equals(item.getEventoClienteId())) {
            return new MovimentoContagemResult(item, command.getEventoClienteId(), item.getQuantidade(), true);
        }

        Integer anterior = item.getQuantidade();
        int nova = validatorContagem.calcularNovaQuantidade(
                anterior, command.getTipo(), command.getQuantidadeDelta());

        item.registrarQuantidade(nova, command.getEventoClienteId(), command.getObservacao(), OffsetDateTime.now());
        Contagem salvo = contagemRepository.save(item);

        return new MovimentoContagemResult(salvo, command.getEventoClienteId(), anterior, false);
    }
}
