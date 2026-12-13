package com.easyinventory.contagem.application.usecase;

import com.easyinventory.contagem.api.dto.FinalizarContagemResponse;
import com.easyinventory.contagem.application.validator.ValidatorContagem;
import com.easyinventory.contagem.domain.model.Contagem;
import com.easyinventory.contagem.domain.model.ContagemItem;
import com.easyinventory.contagem.domain.model.StatusContagem;
import com.easyinventory.contagem.domain.model.StatusContagemItem;
import com.easyinventory.contagem.infrastructure.repository.ContagemItemRepository;
import com.easyinventory.contagem.infrastructure.repository.ContagemRepository;
import com.easyinventory.inventario.application.validator.ValidatorInventario;
import com.easyinventory.inventario.domain.model.InventarioItem;
import com.easyinventory.inventario.infrastructure.repository.InventarioItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class FinalizarContagemUseCase {

    private static final short ETAPA_1 = 1;
    private static final short ETAPA_2 = 2;
    private static final short ETAPA_3 = 3;

    private final ValidatorContagem validatorContagem;
    private final ValidatorInventario validatorInventario;
    private final ContagemRepository contagemRepository;
    private final ContagemItemRepository contagemItemRepository;
    private final InventarioItemRepository inventarioItemRepository;

    public FinalizarContagemUseCase(
            ValidatorContagem validatorContagem,
            ValidatorInventario validatorInventario,
            ContagemRepository contagemRepository,
            ContagemItemRepository contagemItemRepository,
            InventarioItemRepository inventarioItemRepository
    ) {
        this.validatorContagem = validatorContagem;
        this.validatorInventario = validatorInventario;
        this.contagemRepository = contagemRepository;
        this.contagemItemRepository = contagemItemRepository;
        this.inventarioItemRepository = inventarioItemRepository;
    }

    @Transactional
    public FinalizarContagemResponse executar(UUID contagemId, UUID usuarioId) {
        Contagem contagem = validatorContagem.validarContagemAberta(contagemId);
        validatorInventario.validarAcessoInventario(contagem.getInventarioId(), usuarioId);

        List<ContagemItem> itensEtapa = contagemItemRepository.findByContagemId(contagemId);
        validatorContagem.validarTodosItensContados(itensEtapa);

        Map<UUID, InventarioItem> invItensPorId = carregarInventarioItens(contagem.getInventarioId());
        Map<UUID, Map<Short, Integer>> historico = carregarHistoricoQuantidades(contagem.getInventarioId());
        OffsetDateTime agora = OffsetDateTime.now();

        List<InventarioItem> paraRecontagem = new ArrayList<>();
        int validados = 0;
        int analiseSupervisor = 0;

        for (ContagemItem itemContagem : itensEtapa) {
            InventarioItem invItem = invItensPorId.get(itemContagem.getInventarioItemId());
            int qtdAtual = itemContagem.getQuantidadeContada();
            Map<Short, Integer> rodadas = historico.getOrDefault(invItem.getId(), Map.of());

            if (concordaNaEtapa(contagem.getNumeroEtapa(), invItem.getQuantidadeOriginal(), rodadas, qtdAtual)) {
                invItem.validarNaEtapa(qtdAtual, contagem.getNumeroEtapa(), usuarioId, agora);
                validados++;
            } else if (contagem.getNumeroEtapa() < ETAPA_3) {
                invItem.enviarParaRecontagem((short) (contagem.getNumeroEtapa() + 1));
                paraRecontagem.add(invItem);
            } else {
                invItem.enviarParaAnaliseSupervisor();
                analiseSupervisor++;
            }
        }

        contagem.encerrar(usuarioId, agora);
        contagemRepository.save(contagem);
        inventarioItemRepository.saveAll(invItensPorId.values());

        Short proximaEtapa = null;
        if (!paraRecontagem.isEmpty()) {
            proximaEtapa = (short) (contagem.getNumeroEtapa() + 1);
            criarProximaEtapa(contagem.getInventarioId(), proximaEtapa, paraRecontagem, agora);
        }

        return new FinalizarContagemResponse(
                contagemId,
                contagem.getNumeroEtapa(),
                validados,
                paraRecontagem.size(),
                analiseSupervisor,
                proximaEtapa
        );
    }

    private boolean concordaNaEtapa(short etapa, int esperado, Map<Short, Integer> rodadas, int qtdAtual) {
        if (etapa == ETAPA_1) {
            return qtdAtual == esperado;
        }
        if (etapa == ETAPA_2) {
            Integer c1 = rodadas.get(ETAPA_1);
            return c1 != null && qtdAtual == c1;
        }
        Integer c1 = rodadas.get(ETAPA_1);
        Integer c2 = rodadas.get(ETAPA_2);
        return (c1 != null && qtdAtual == c1) || (c2 != null && qtdAtual == c2);
    }

    private void criarProximaEtapa(UUID inventarioId, short proximaEtapa, List<InventarioItem> itens, OffsetDateTime agora) {
        Contagem nova = contagemRepository.save(new Contagem(
                UUID.randomUUID(),
                inventarioId,
                proximaEtapa,
                StatusContagem.ABERTA,
                agora
        ));
        List<ContagemItem> novosItens = itens.stream()
                .map(invItem -> new ContagemItem(
                        UUID.randomUUID(),
                        nova.getId(),
                        invItem.getId(),
                        null,
                        StatusContagemItem.PENDENTE
                ))
                .toList();
        contagemItemRepository.saveAll(novosItens);
    }

    private Map<UUID, InventarioItem> carregarInventarioItens(UUID inventarioId) {
        return inventarioItemRepository.findByInventarioIdOrderByDescricaoSnapshotAsc(inventarioId).stream()
                .collect(Collectors.toMap(InventarioItem::getId, Function.identity()));
    }

    private Map<UUID, Map<Short, Integer>> carregarHistoricoQuantidades(UUID inventarioId) {
        Map<UUID, Map<Short, Integer>> historico = new HashMap<>();
        List<Contagem> contagens = contagemRepository.findByInventarioIdOrderByNumeroEtapaAsc(inventarioId);
        for (Contagem c : contagens) {
            for (ContagemItem ci : contagemItemRepository.findByContagemId(c.getId())) {
                if (ci.getQuantidadeContada() != null) {
                    historico.computeIfAbsent(ci.getInventarioItemId(), k -> new HashMap<>())
                            .put(c.getNumeroEtapa(), ci.getQuantidadeContada());
                }
            }
        }
        return historico;
    }
}
