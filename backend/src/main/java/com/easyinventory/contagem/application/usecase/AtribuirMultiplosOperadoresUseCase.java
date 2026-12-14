package com.easyinventory.contagem.application.usecase;

import com.easyinventory.cliente.application.validator.ValidatorCliente;
import com.easyinventory.contagem.application.command.AtribuirOperadoresCommand;
import com.easyinventory.contagem.application.result.AtribuicaoResult;
import com.easyinventory.contagem.application.validator.ValidatorContagem;
import com.easyinventory.contagem.domain.exception.OperadorRepetidoNaRecontagemException;
import com.easyinventory.contagem.domain.model.Contagem;
import com.easyinventory.contagem.domain.model.ContagemOperador;
import com.easyinventory.contagem.domain.model.ContagemRodada;
import com.easyinventory.contagem.infrastructure.repository.ContagemOperadorRepository;
import com.easyinventory.contagem.infrastructure.repository.ContagemRepository;
import com.easyinventory.inventario.application.validator.ValidatorInventario;
import com.easyinventory.inventario.domain.model.Inventario;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
public class AtribuirMultiplosOperadoresUseCase {

        private final ValidatorContagem validatorContagem;
        private final ValidatorInventario validatorInventario;
        private final ValidatorCliente validatorCliente;
        private final ContagemOperadorRepository contagemOperadorRepository;
        private final ContagemRepository contagemRepository;

        public AtribuirMultiplosOperadoresUseCase(
                        ValidatorContagem validatorContagem,
                        ValidatorInventario validatorInventario,
                        ValidatorCliente validatorCliente,
                        ContagemOperadorRepository contagemOperadorRepository,
                        ContagemRepository contagemRepository) {
                this.validatorContagem = validatorContagem;
                this.validatorInventario = validatorInventario;
                this.validatorCliente = validatorCliente;
                this.contagemOperadorRepository = contagemOperadorRepository;
                this.contagemRepository = contagemRepository;
        }

        @Transactional
        public List<AtribuicaoResult> executar(AtribuirOperadoresCommand command) {
                ContagemRodada rodada = validatorContagem.validarRodadaAberta(command.getRodadaId());
                Inventario inventario = validatorInventario.validarAcessoInventario(
                                rodada.getInventarioId(), command.getSolicitanteId());

                List<UUID> usuarioIds = command.getUsuarioIds().stream().distinct().toList();
                usuarioIds.forEach(uid -> validatorCliente.validarUsuarioPertenceAoCliente(inventario.getClienteId(),
                                uid));

                List<ContagemOperador> operadores = usuarioIds.stream()
                                .map(uid -> obterOuCriarOperador(command.getRodadaId(), uid))
                                .toList();

                List<Contagem> livres = contagemRepository.findByRodadaId(command.getRodadaId()).stream()
                                .filter(c -> c.getUsuarioId() == null)
                                .toList();

                Map<UUID, Set<UUID>> operadoresAnteriores = validatorContagem.carregarOperadoresAnterioresPorItem(
                                rodada.getInventarioId(), rodada.getNumeroContagem());

                Map<UUID, Integer> totaisPorUsuario = distribuirEquilibrado(livres, operadores, operadoresAnteriores);
                contagemRepository.saveAll(livres);

                return operadores.stream()
                                .map(op -> new AtribuicaoResult(op,
                                                totaisPorUsuario.getOrDefault(op.getUsuarioId(), 0)))
                                .toList();
        }

        private Map<UUID, Integer> distribuirEquilibrado(
                        List<Contagem> itensLivres,
                        List<ContagemOperador> operadores,
                        Map<UUID, Set<UUID>> operadoresAnteriores) {
                Map<UUID, Integer> totais = new HashMap<>();
                int indice = 0;
                for (Contagem item : itensLivres) {
                        Set<UUID> bloqueados = operadoresAnteriores.getOrDefault(item.getItemInventarioId(), Set.of());
                        List<ContagemOperador> elegiveis = operadores.stream()
                                        .filter(op -> !bloqueados.contains(op.getUsuarioId()))
                                        .toList();
                        if (elegiveis.isEmpty()) {
                                throw new OperadorRepetidoNaRecontagemException(
                                                "Não há operador distinto disponível para recontagem de todos os itens selecionados.");
                        }
                        ContagemOperador alvo = elegiveis.get(indice % elegiveis.size());
                        item.atribuirOperador(alvo.getUsuarioId());
                        totais.merge(alvo.getUsuarioId(), 1, Integer::sum);
                        indice++;
                }
                return totais;
        }

        private ContagemOperador obterOuCriarOperador(UUID rodadaId, UUID usuarioId) {
                return contagemOperadorRepository.findByRodadaIdAndUsuarioId(rodadaId, usuarioId)
                                .orElseGet(() -> contagemOperadorRepository.save(new ContagemOperador(
                                                UUID.randomUUID(),
                                                rodadaId,
                                                usuarioId,
                                                false,
                                                null)));
        }
}
