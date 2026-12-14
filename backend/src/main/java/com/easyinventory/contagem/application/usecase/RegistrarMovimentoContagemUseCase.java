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

        Contagem linhaContagem = validatorContagem.validarItemDoOperador(
                command.getRodadaId(), command.getContagemId(), command.getUsuarioId());
        validatorContagem.validarOperadorDistintoDeRodadasAnteriores(
                rodada, linhaContagem.getItemInventarioId(), command.getUsuarioId());

        if (command.getEventoClienteId().equals(linhaContagem.getEventoClienteId())) {
            return new MovimentoContagemResult(
                    linhaContagem, command.getEventoClienteId(), linhaContagem.getQuantidade(), true);
        }

        Integer quantidadeAnterior = linhaContagem.getQuantidade();
        int novaQuantidade = validatorContagem.calcularNovaQuantidade(
                quantidadeAnterior, command.getTipo(), command.getQuantidadeInformada());

        linhaContagem.registrarQuantidade(
                novaQuantidade, command.getEventoClienteId(), command.getObservacao(), OffsetDateTime.now());
        Contagem salvo = contagemRepository.save(linhaContagem);

        return new MovimentoContagemResult(salvo, command.getEventoClienteId(), quantidadeAnterior, false);
    }
}
