package com.easyinventory.contagem.application.validator;

import com.easyinventory.auth.domain.model.Usuario;
import com.easyinventory.auth.infrastructure.repository.UsuarioRepository;
import com.easyinventory.contagem.domain.exception.ContagemEtapaFechadaException;
import com.easyinventory.contagem.domain.exception.ContagemNaoEncontradaException;
import com.easyinventory.contagem.domain.exception.ItemForaDaAtribuicaoException;
import com.easyinventory.contagem.domain.exception.ItensPendentesContagemException;
import com.easyinventory.contagem.domain.exception.OperadorRepetidoNaRecontagemException;
import com.easyinventory.contagem.domain.exception.QuantidadeInvalidaException;
import com.easyinventory.contagem.domain.model.Contagem;
import com.easyinventory.contagem.domain.model.ContagemOperador;
import com.easyinventory.contagem.domain.model.ContagemRodada;
import com.easyinventory.contagem.domain.model.TipoMovimentoContagem;
import com.easyinventory.contagem.infrastructure.repository.ContagemOperadorRepository;
import com.easyinventory.contagem.infrastructure.repository.ContagemRepository;
import com.easyinventory.contagem.infrastructure.repository.ContagemRodadaRepository;
import com.easyinventory.inventario.domain.model.ItemInventario;
import com.easyinventory.inventario.infrastructure.repository.ItemInventarioRepository;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class ValidatorContagem {

    private final ContagemRodadaRepository contagemRodadaRepository;
    private final ContagemOperadorRepository contagemOperadorRepository;
    private final ContagemRepository contagemRepository;
    private final UsuarioRepository usuarioRepository;
    private final ItemInventarioRepository itemInventarioRepository;

    public ValidatorContagem(
            ContagemRodadaRepository contagemRodadaRepository,
            ContagemOperadorRepository contagemOperadorRepository,
            ContagemRepository contagemRepository,
            UsuarioRepository usuarioRepository,
            ItemInventarioRepository itemInventarioRepository
    ) {
        this.contagemRodadaRepository = contagemRodadaRepository;
        this.contagemOperadorRepository = contagemOperadorRepository;
        this.contagemRepository = contagemRepository;
        this.usuarioRepository = usuarioRepository;
        this.itemInventarioRepository = itemInventarioRepository;
    }

    public ContagemRodada validarRodadaAberta(UUID rodadaId) {
        ContagemRodada rodada = contagemRodadaRepository.findById(rodadaId)
                .orElseThrow(() -> new ContagemNaoEncontradaException("Rodada de contagem não encontrada."));
        if (rodada.isFechada()) {
            throw new ContagemEtapaFechadaException("Esta rodada de contagem já foi fechada.");
        }
        return rodada;
    }

    public ContagemOperador validarOperadorNaRodada(UUID rodadaId, UUID usuarioId) {
        return contagemOperadorRepository.findByRodadaIdAndUsuarioId(rodadaId, usuarioId)
                .orElseThrow(() -> new ItemForaDaAtribuicaoException(
                        "Usuário não foi designado para esta rodada de contagem."
                ));
    }

    public Contagem validarItemDoOperador(UUID rodadaId, UUID contagemId, UUID usuarioId) {
        Contagem item = contagemRepository.findByIdAndRodadaId(contagemId, rodadaId)
                .orElseThrow(() -> new ContagemNaoEncontradaException("Item não encontrado nesta rodada."));
        if (!usuarioId.equals(item.getUsuarioId())) {
            throw new ItemForaDaAtribuicaoException("Item não pertence à lista deste operador.");
        }
        return item;
    }

    public int calcularNovaQuantidade(
            Integer quantidadeAtual,
            TipoMovimentoContagem tipoMovimento,
            int quantidadeInformada
    ) {
        int quantidadeBase = quantidadeAtual != null ? quantidadeAtual : 0;
        int novaQuantidade = switch (tipoMovimento) {
            case INCREMENTO -> quantidadeBase + quantidadeInformada;
            case DECREMENTO -> quantidadeBase - quantidadeInformada;
            case AJUSTE -> quantidadeInformada;
            case CONFIRMACAO_ZERO -> 0;
        };
        if (novaQuantidade < 0) {
            throw new QuantidadeInvalidaException("A quantidade contada não pode ser negativa.");
        }
        return novaQuantidade;
    }

    public void validarTodosItensContados(List<Contagem> itens) {
        if (itens.isEmpty()) {
            throw new ItensPendentesContagemException("Não há itens para finalizar.");
        }
        long naoContados = itens.stream().filter(i -> i.getQuantidade() == null).count();
        if (naoContados > 0) {
            throw new ItensPendentesContagemException(
                    "Faltam " + naoContados + " item(ns) sem contagem. Conte ou confirme zero antes de finalizar."
            );
        }
    }

    public Map<UUID, Set<UUID>> carregarOperadoresAnterioresPorItem(UUID inventarioId, short numeroContagemAtual) {
        Map<UUID, Set<UUID>> mapa = new HashMap<>();
        if (numeroContagemAtual <= 1) {
            return mapa;
        }
        for (Contagem c : contagemRepository.findByInventarioId(inventarioId)) {
            if (c.getNumeroContagem() < numeroContagemAtual && c.getUsuarioId() != null) {
                mapa.computeIfAbsent(c.getItemInventarioId(), k -> new HashSet<>())
                        .add(c.getUsuarioId());
            }
        }
        return mapa;
    }

    public void validarOperadorDistintoDeRodadasAnteriores(
            ContagemRodada rodada,
            UUID itemInventarioId,
            UUID usuarioId
    ) {
        if (rodada.getNumeroContagem() <= 1) {
            return;
        }
        boolean jaContouAntes = contagemRepository.findByInventarioId(rodada.getInventarioId()).stream()
                .anyMatch(c -> c.getNumeroContagem() < rodada.getNumeroContagem()
                        && c.getItemInventarioId().equals(itemInventarioId)
                        && usuarioId.equals(c.getUsuarioId()));
        if (jaContouAntes) {
            throw new OperadorRepetidoNaRecontagemException(
                    "Operador já realizou contagem deste item em rodada anterior."
            );
        }
    }

    public List<ContagemOperador> filtrarOperadoresElegiveisParaItem(
            UUID itemInventarioId,
            List<ContagemOperador> operadores,
            Map<UUID, Set<UUID>> operadoresAnteriores
    ) {
        Set<UUID> bloqueados = operadoresAnteriores.getOrDefault(itemInventarioId, Set.of());
        List<ContagemOperador> elegiveis = operadores.stream()
                .filter(op -> !bloqueados.contains(op.getUsuarioId()))
                .toList();
        if (elegiveis.isEmpty()) {
            throw new OperadorRepetidoNaRecontagemException(
                    montarMensagemOperadorRepetido(itemInventarioId, operadores)
            );
        }
        return elegiveis;
    }

    public List<UUID> filtrarIdsOperadoresElegiveisParaItem(
            UUID itemInventarioId,
            List<UUID> usuarioIds,
            Map<UUID, Set<UUID>> operadoresAnteriores
    ) {
        Set<UUID> bloqueados = operadoresAnteriores.getOrDefault(itemInventarioId, Set.of());
        List<UUID> elegiveis = usuarioIds.stream()
                .filter(id -> !bloqueados.contains(id))
                .toList();
        if (elegiveis.isEmpty()) {
            throw new OperadorRepetidoNaRecontagemException(
                    montarMensagemOperadorRepetidoPorIds(itemInventarioId, usuarioIds)
            );
        }
        return elegiveis;
    }

    public void validarOperadorNaoFinalizouRodada(ContagemOperador operador) {
        if (operador.isFinalizada()) {
            throw new ContagemEtapaFechadaException(
                    "Um dos operadores selecionados já finalizou sua contagem nesta rodada."
            );
        }
    }

    private String montarMensagemOperadorRepetido(UUID itemInventarioId, List<ContagemOperador> operadores) {
        List<UUID> idsOperadores = operadores.stream().map(ContagemOperador::getUsuarioId).toList();
        return montarMensagemOperadorRepetidoPorIds(itemInventarioId, idsOperadores);
    }

    private String montarMensagemOperadorRepetidoPorIds(UUID itemInventarioId, List<UUID> idsOperadores) {
        String nomeItem = itemInventarioRepository.findById(itemInventarioId)
                .map(ItemInventario::getNome)
                .orElse("selecionado");
        String nomesOperadores = usuarioRepository.findAllById(idsOperadores).stream()
                .map(Usuario::getNome)
                .collect(Collectors.joining(", "));
        if (nomesOperadores.isBlank()) {
            nomesOperadores = "O operador selecionado";
        }
        if (idsOperadores.size() == 1) {
            return nomesOperadores + " já realizou a contagem do item \"" + nomeItem
                    + "\" que gerou divergência. Selecione outro operador.";
        }
        return "Os operadores selecionados (" + nomesOperadores + ") já contaram o item \"" + nomeItem
                + "\" em rodadas anteriores. Selecione outro operador.";
    }
}
