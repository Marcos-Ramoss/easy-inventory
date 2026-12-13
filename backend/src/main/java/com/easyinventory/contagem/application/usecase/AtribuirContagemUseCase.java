package com.easyinventory.contagem.application.usecase;

import com.easyinventory.contagem.api.dto.AtribuicaoResponse;
import com.easyinventory.contagem.api.dto.AtribuirContagemRequest;
import com.easyinventory.contagem.application.mapper.ContagemMapper;
import com.easyinventory.contagem.application.validator.ValidatorContagem;
import com.easyinventory.contagem.domain.model.Atribuicao;
import com.easyinventory.contagem.domain.model.Contagem;
import com.easyinventory.contagem.domain.model.ContagemItem;
import com.easyinventory.contagem.infrastructure.repository.AtribuicaoRepository;
import com.easyinventory.contagem.infrastructure.repository.ContagemItemRepository;
import com.easyinventory.inventario.application.validator.ValidatorInventario;
import com.easyinventory.inventario.domain.model.InventarioItem;
import com.easyinventory.inventario.infrastructure.repository.InventarioItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class AtribuirContagemUseCase {

    private static final String STATUS_ATRIBUICAO_ATIVA = "ATIVA";

    private final ValidatorContagem validatorContagem;
    private final ValidatorInventario validatorInventario;
    private final AtribuicaoRepository atribuicaoRepository;
    private final ContagemItemRepository contagemItemRepository;
    private final InventarioItemRepository inventarioItemRepository;
    private final ContagemMapper contagemMapper;

    public AtribuirContagemUseCase(
            ValidatorContagem validatorContagem,
            ValidatorInventario validatorInventario,
            AtribuicaoRepository atribuicaoRepository,
            ContagemItemRepository contagemItemRepository,
            InventarioItemRepository inventarioItemRepository,
            ContagemMapper contagemMapper
    ) {
        this.validatorContagem = validatorContagem;
        this.validatorInventario = validatorInventario;
        this.atribuicaoRepository = atribuicaoRepository;
        this.contagemItemRepository = contagemItemRepository;
        this.inventarioItemRepository = inventarioItemRepository;
        this.contagemMapper = contagemMapper;
    }

    @Transactional
    public AtribuicaoResponse executar(UUID contagemId, AtribuirContagemRequest request, UUID solicitanteId) {
        Contagem contagem = validatorContagem.validarContagemAberta(contagemId);
        validatorInventario.validarAcessoInventario(contagem.getInventarioId(), solicitanteId);

        Atribuicao atribuicao = obterOuCriarAtribuicao(contagemId, request);
        List<ContagemItem> itensParaAtribuir = filtrarItensElegiveis(contagem, request.getLocalId());
        itensParaAtribuir.forEach(item -> item.atribuir(atribuicao.getId()));
        contagemItemRepository.saveAll(itensParaAtribuir);

        return contagemMapper.toAtribuicaoResponse(atribuicao, itensParaAtribuir.size());
    }

    private Atribuicao obterOuCriarAtribuicao(UUID contagemId, AtribuirContagemRequest request) {
        return atribuicaoRepository.findByContagemIdAndUsuarioId(contagemId, request.getUsuarioId())
                .orElseGet(() -> atribuicaoRepository.save(new Atribuicao(
                        UUID.randomUUID(),
                        contagemId,
                        request.getUsuarioId(),
                        request.getLocalId(),
                        STATUS_ATRIBUICAO_ATIVA
                )));
    }

    private List<ContagemItem> filtrarItensElegiveis(Contagem contagem, UUID localId) {
        List<ContagemItem> todos = contagemItemRepository.findByContagemId(contagem.getId());
        if (localId == null) {
            return todos.stream()
                    .filter(item -> item.getAtribuicaoId() == null)
                    .toList();
        }
        Map<UUID, InventarioItem> invItensPorId = inventarioItemRepository
                .findByInventarioIdOrderByDescricaoSnapshotAsc(contagem.getInventarioId()).stream()
                .collect(Collectors.toMap(InventarioItem::getId, Function.identity()));

        return todos.stream()
                .filter(item -> item.getAtribuicaoId() == null)
                .filter(item -> {
                    InventarioItem invItem = invItensPorId.get(item.getInventarioItemId());
                    return invItem != null && localId.equals(invItem.getLocalId());
                })
                .toList();
    }
}
