package com.easyinventory.inventario.application.usecase;

import com.easyinventory.inventario.api.dto.InventarioItemResponse;
import com.easyinventory.inventario.api.dto.ResolverExcecaoRequest;
import com.easyinventory.inventario.application.mapper.InventarioMapper;
import com.easyinventory.inventario.application.validator.ValidatorInventario;
import com.easyinventory.inventario.domain.exception.InventarioNaoEncontradoException;
import com.easyinventory.inventario.domain.exception.InventarioStatusInvalidoException;
import com.easyinventory.inventario.domain.model.InventarioItem;
import com.easyinventory.inventario.domain.model.Ocorrencia;
import com.easyinventory.inventario.domain.model.StatusInventarioItem;
import com.easyinventory.inventario.infrastructure.repository.InventarioItemRepository;
import com.easyinventory.inventario.infrastructure.repository.OcorrenciaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.UUID;

@Service
public class ResolverExcecaoItemUseCase {

    private static final short ETAPA_SUPERVISOR = 3;
    private static final String TIPO_EXCECAO_DIVERGENCIA = "DIVERGENCIA_3_CONTAGENS";
    private static final String STATUS_RESOLVIDA = "RESOLVIDA";

    private final ValidatorInventario validatorInventario;
    private final InventarioItemRepository inventarioItemRepository;
    private final OcorrenciaRepository ocorrenciaRepository;
    private final InventarioMapper inventarioMapper;

    public ResolverExcecaoItemUseCase(
            ValidatorInventario validatorInventario,
            InventarioItemRepository inventarioItemRepository,
            OcorrenciaRepository ocorrenciaRepository,
            InventarioMapper inventarioMapper
    ) {
        this.validatorInventario = validatorInventario;
        this.inventarioItemRepository = inventarioItemRepository;
        this.ocorrenciaRepository = ocorrenciaRepository;
        this.inventarioMapper = inventarioMapper;
    }

    @Transactional
    public InventarioItemResponse executar(
            UUID inventarioId,
            UUID itemId,
            ResolverExcecaoRequest request,
            UUID supervisorId
    ) {
        validatorInventario.validarAcessoInventario(inventarioId, supervisorId);
        InventarioItem item = inventarioItemRepository.findById(itemId)
                .filter(i -> i.getInventarioId().equals(inventarioId))
                .orElseThrow(() -> new InventarioNaoEncontradoException("Item não encontrado neste inventário."));

        if (item.getStatus() != StatusInventarioItem.ANALISE_SUPERVISOR) {
            throw new InventarioStatusInvalidoException(
                    "Somente itens em ANALISE_SUPERVISOR podem ser resolvidos como exceção."
            );
        }

        OffsetDateTime agora = OffsetDateTime.now();
        item.validarNaEtapa(request.getQuantidadeValidada(), ETAPA_SUPERVISOR, supervisorId, agora);
        inventarioItemRepository.save(item);

        ocorrenciaRepository.save(new Ocorrencia(
                UUID.randomUUID(),
                inventarioId,
                itemId,
                null,
                TIPO_EXCECAO_DIVERGENCIA,
                request.getQuantidadeValidada(),
                STATUS_RESOLVIDA,
                request.getJustificativa().trim(),
                supervisorId,
                agora,
                agora
        ));

        return inventarioMapper.toItemResponse(item);
    }
}
