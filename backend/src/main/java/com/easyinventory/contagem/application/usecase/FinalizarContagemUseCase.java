package com.easyinventory.contagem.application.usecase;

import com.easyinventory.contagem.application.result.FinalizarContagemResult;
import com.easyinventory.contagem.application.validator.ValidatorContagem;
import com.easyinventory.contagem.domain.model.Contagem;
import com.easyinventory.contagem.domain.model.ContagemRodada;
import com.easyinventory.contagem.domain.model.StatusContagemLinha;
import com.easyinventory.contagem.infrastructure.repository.ContagemRepository;
import com.easyinventory.contagem.infrastructure.repository.ContagemRodadaRepository;
import com.easyinventory.inventario.application.validator.ValidatorInventario;
import com.easyinventory.inventario.domain.model.ItemInventario;
import com.easyinventory.inventario.infrastructure.repository.ItemInventarioRepository;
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

    private static final short RODADA_1 = 1;
    private static final short RODADA_2 = 2;
    private static final short RODADA_3 = 3;

    private final ValidatorContagem validatorContagem;
    private final ValidatorInventario validatorInventario;
    private final ContagemRodadaRepository contagemRodadaRepository;
    private final ContagemRepository contagemRepository;
    private final ItemInventarioRepository itemInventarioRepository;

    public FinalizarContagemUseCase(
            ValidatorContagem validatorContagem,
            ValidatorInventario validatorInventario,
            ContagemRodadaRepository contagemRodadaRepository,
            ContagemRepository contagemRepository,
            ItemInventarioRepository itemInventarioRepository
    ) {
        this.validatorContagem = validatorContagem;
        this.validatorInventario = validatorInventario;
        this.contagemRodadaRepository = contagemRodadaRepository;
        this.contagemRepository = contagemRepository;
        this.itemInventarioRepository = itemInventarioRepository;
    }

    @Transactional
    public FinalizarContagemResult executar(UUID rodadaId, UUID usuarioId) {
        ContagemRodada rodada = validatorContagem.validarRodadaAberta(rodadaId);
        validatorInventario.validarAcessoInventario(rodada.getInventarioId(), usuarioId);

        List<Contagem> linhasRodada = contagemRepository.findByRodadaId(rodadaId);
        validatorContagem.validarTodosItensContados(linhasRodada);

        Map<UUID, ItemInventario> itensPorId = carregarItens(rodada.getInventarioId());
        Map<UUID, Map<Short, Integer>> historico = carregarHistorico(rodada.getInventarioId());
        OffsetDateTime agora = OffsetDateTime.now();

        List<ItemInventario> paraRecontagem = new ArrayList<>();
        int validados = 0;
        int analiseSupervisor = 0;

        for (Contagem linha : linhasRodada) {
            ItemInventario item = itensPorId.get(linha.getItemInventarioId());
            int qtdAtual = linha.getQuantidade();
            Map<Short, Integer> rodadas = historico.getOrDefault(item.getId(), Map.of());

            // REGRA DE CONCILIAÇÃO POR RODADA:
            // - 1ª Rodada: valida imediatamente se bater com o estoque do sistema; senão, vai para 2ª Rodada.
            // - 2ª Rodada: valida se bater com o sistema OU com a 1ª contagem; senão, vai para 3ª Rodada.
            // - 3ª Rodada (última): assume a 3ª contagem como desempate final (mesmo se as 3 diferirem)
            //   para registrar a quantidade validada e a divergência sem travar o fechamento do inventário.
            if (concordaNaRodada(rodada.getNumeroContagem(), item.getQuantidadeSistema(), rodadas, qtdAtual)) {
                item.validarNaRodada(qtdAtual, rodada.getNumeroContagem());
                validados++;
            } else if (rodada.getNumeroContagem() < RODADA_3) {
                item.enviarParaRecontagem();
                paraRecontagem.add(item);
            } else {
                item.validarNaRodada(qtdAtual, RODADA_3);
                validados++;
            }
        }

        rodada.fechar(usuarioId, agora);
        contagemRodadaRepository.save(rodada);
        itemInventarioRepository.saveAll(itensPorId.values());

        // REGRA DAS 3 RODADAS OBRIGATÓRIAS EM contagem_rodada:
        // - Se houver divergências e ainda não estivermos na 3ª rodada, abre a próxima rodada para contagem.
        // - Se NÃO houver mais divergências antes da 3ª rodada (ex.: zerou na 1ª ou na 2ª),
        //   abre e fecha automaticamente as rodadas restantes até a 3ª na tabela contagem_rodada,
        //   preservando o histórico completo de abertura/fechamento sem exigir contagem física.
        Short proximaRodada = null;
        if (!paraRecontagem.isEmpty() && rodada.getNumeroContagem() < RODADA_3) {
            proximaRodada = (short) (rodada.getNumeroContagem() + 1);
            criarProximaRodada(rodada.getInventarioId(), proximaRodada, paraRecontagem, agora);
        } else if (rodada.getNumeroContagem() < RODADA_3) {
            encerrarRodadasRestantesSemContagem(rodada.getInventarioId(), rodada.getNumeroContagem(), usuarioId, agora);
        }

        return new FinalizarContagemResult(
                rodadaId,
                rodada.getNumeroContagem(),
                validados,
                paraRecontagem.size(),
                analiseSupervisor,
                proximaRodada
        );
    }

    private void encerrarRodadasRestantesSemContagem(
            UUID inventarioId,
            short rodadaAtual,
            UUID usuarioId,
            OffsetDateTime agora
    ) {
        for (short numero = (short) (rodadaAtual + 1); numero <= RODADA_3; numero++) {
            contagemRodadaRepository.save(new ContagemRodada(
                    UUID.randomUUID(),
                    inventarioId,
                    numero,
                    true,
                    agora,
                    agora,
                    usuarioId
            ));
        }
    }

    // Verifica se a quantidade contada na rodada atual concorda com o esperado para encerrar o item:
    // - Rodada 1: concorda apenas com o estoque do sistema.
    // - Rodada 2: concorda com o sistema OU com a 1ª contagem.
    // - Rodada 3: concorda com o sistema, 1ª ou 2ª contagem.
    private boolean concordaNaRodada(
            short numeroRodada,
            int quantidadeSistema,
            Map<Short, Integer> historicoRodadas,
            int quantidadeContada
    ) {
        if (numeroRodada == RODADA_1) {
            return quantidadeContada == quantidadeSistema;
        }
        Integer contagemRodada1 = historicoRodadas.get(RODADA_1);
        if (numeroRodada == RODADA_2) {
            return quantidadeContada == quantidadeSistema
                    || (contagemRodada1 != null && quantidadeContada == contagemRodada1);
        }
        Integer contagemRodada2 = historicoRodadas.get(RODADA_2);
        return quantidadeContada == quantidadeSistema
                || (contagemRodada1 != null && quantidadeContada == contagemRodada1)
                || (contagemRodada2 != null && quantidadeContada == contagemRodada2);
    }

    private void criarProximaRodada(UUID inventarioId, short proxima, List<ItemInventario> itens, OffsetDateTime agora) {
        ContagemRodada nova = contagemRodadaRepository.save(new ContagemRodada(
                UUID.randomUUID(),
                inventarioId,
                proxima,
                false,
                agora,
                null,
                null
        ));
        List<Contagem> novasLinhas = itens.stream()
                .map(item -> new Contagem(
                        UUID.randomUUID(),
                        item.getId(),
                        inventarioId,
                        nova.getId(),
                        proxima,
                        null,
                        StatusContagemLinha.PENDENTE
                ))
                .toList();
        contagemRepository.saveAll(novasLinhas);
    }

    private Map<UUID, ItemInventario> carregarItens(UUID inventarioId) {
        return itemInventarioRepository.findByInventarioIdOrderByLinhaAsc(inventarioId).stream()
                .collect(Collectors.toMap(ItemInventario::getId, Function.identity()));
    }

    private Map<UUID, Map<Short, Integer>> carregarHistorico(UUID inventarioId) {
        Map<UUID, Map<Short, Integer>> historico = new HashMap<>();
        for (Contagem c : contagemRepository.findByInventarioId(inventarioId)) {
            if (c.getQuantidade() != null) {
                historico.computeIfAbsent(c.getItemInventarioId(), k -> new HashMap<>())
                        .put(c.getNumeroContagem(), c.getQuantidade());
            }
        }
        return historico;
    }
}
