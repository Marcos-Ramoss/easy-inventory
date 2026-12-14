package com.easyinventory.inventario.application.usecase;

import com.easyinventory.inventario.application.command.ResolverExcecaoCommand;
import com.easyinventory.inventario.application.validator.ValidatorInventario;
import com.easyinventory.inventario.domain.exception.InventarioNaoEncontradoException;
import com.easyinventory.inventario.domain.exception.InventarioStatusInvalidoException;
import com.easyinventory.inventario.domain.model.ItemInventario;
import com.easyinventory.inventario.domain.model.Ocorrencia;
import com.easyinventory.inventario.domain.model.StatusInventarioItem;
import com.easyinventory.inventario.infrastructure.repository.ItemInventarioRepository;
import com.easyinventory.inventario.infrastructure.repository.OcorrenciaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.UUID;

@Service
public class ResolverExcecaoItemUseCase {

    private static final short RODADA_SUPERVISOR = 3;
    private static final String TIPO_EXCECAO_DIVERGENCIA = "DIVERGENCIA_3_CONTAGENS";

    private final ValidatorInventario validatorInventario;
    private final ItemInventarioRepository itemInventarioRepository;
    private final OcorrenciaRepository ocorrenciaRepository;

    public ResolverExcecaoItemUseCase(
            ValidatorInventario validatorInventario,
            ItemInventarioRepository itemInventarioRepository,
            OcorrenciaRepository ocorrenciaRepository
    ) {
        this.validatorInventario = validatorInventario;
        this.itemInventarioRepository = itemInventarioRepository;
        this.ocorrenciaRepository = ocorrenciaRepository;
    }

    @Transactional
    public ItemInventario executar(ResolverExcecaoCommand command) {
        validatorInventario.validarAcessoInventario(command.getInventarioId(), command.getSupervisorId());
        ItemInventario item = itemInventarioRepository.findById(command.getItemId())
                .filter(i -> i.getInventarioId().equals(command.getInventarioId()))
                .orElseThrow(() -> new InventarioNaoEncontradoException("Item não encontrado neste inventário."));

        if (item.getStatus() != StatusInventarioItem.ANALISE_SUPERVISOR) {
            throw new InventarioStatusInvalidoException(
                    "Somente itens em ANALISE_SUPERVISOR podem ser resolvidos como exceção."
            );
        }

        item.validarNaRodada(command.getQuantidadeValidada(), RODADA_SUPERVISOR);
        ItemInventario salvo = itemInventarioRepository.save(item);

        ocorrenciaRepository.save(new Ocorrencia(
                UUID.randomUUID(),
                command.getInventarioId(),
                command.getItemId(),
                TIPO_EXCECAO_DIVERGENCIA,
                command.getQuantidadeValidada(),
                command.getJustificativa(),
                command.getSupervisorId(),
                OffsetDateTime.now()
        ));

        return salvo;
    }
}
