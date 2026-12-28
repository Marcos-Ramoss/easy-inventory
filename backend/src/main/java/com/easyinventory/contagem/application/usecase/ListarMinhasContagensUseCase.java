package com.easyinventory.contagem.application.usecase;

import com.easyinventory.auth.domain.model.PerfilUsuario;
import com.easyinventory.auth.domain.model.Usuario;
import com.easyinventory.contagem.application.result.MinhaContagemResult;
import com.easyinventory.contagem.application.validator.ValidatorContagem;
import com.easyinventory.contagem.domain.model.Contagem;
import com.easyinventory.contagem.domain.model.ContagemOperador;
import com.easyinventory.contagem.domain.model.ContagemRodada;
import com.easyinventory.contagem.infrastructure.repository.ContagemOperadorRepository;
import com.easyinventory.contagem.infrastructure.repository.ContagemRepository;
import com.easyinventory.contagem.infrastructure.repository.ContagemRodadaRepository;
import com.easyinventory.inventario.domain.model.Inventario;
import com.easyinventory.inventario.infrastructure.repository.InventarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ListarMinhasContagensUseCase {

    private final ValidatorContagem validatorContagem;
    private final ContagemOperadorRepository contagemOperadorRepository;
    private final ContagemRodadaRepository contagemRodadaRepository;
    private final ContagemRepository contagemRepository;
    private final InventarioRepository inventarioRepository;

    public ListarMinhasContagensUseCase(
            ValidatorContagem validatorContagem,
            ContagemOperadorRepository contagemOperadorRepository,
            ContagemRodadaRepository contagemRodadaRepository,
            ContagemRepository contagemRepository,
            InventarioRepository inventarioRepository
    ) {
        this.validatorContagem = validatorContagem;
        this.contagemOperadorRepository = contagemOperadorRepository;
        this.contagemRodadaRepository = contagemRodadaRepository;
        this.contagemRepository = contagemRepository;
        this.inventarioRepository = inventarioRepository;
    }

    @Transactional(readOnly = true)
    public List<MinhaContagemResult> executar(UUID usuarioId) {
        Usuario usuario = validatorContagem.validarUsuario(usuarioId);
        List<Inventario> inventarios = usuario.getPerfil() == PerfilUsuario.ADMIN
                ? inventarioRepository.findAll()
                : inventarioRepository.findByClienteIdOrderByCriadoEmDesc(usuario.getClienteId());
        if (inventarios.isEmpty()) {
            return List.of();
        }

        Map<UUID, Inventario> inventariosPorId = inventarios.stream()
                .collect(Collectors.toMap(Inventario::getId, Function.identity()));
        Map<UUID, ContagemOperador> operadoresPorRodada = contagemOperadorRepository.findByUsuarioId(usuarioId).stream()
                .collect(Collectors.toMap(ContagemOperador::getRodadaId, Function.identity(), (a, b) -> a));

        List<ContagemRodada> rodadas = contagemRodadaRepository
                .findByInventarioIdInOrderByDataHoraInicioDesc(inventarios.stream().map(Inventario::getId).toList());

        return rodadas.stream()
                .filter(rodada -> !rodada.isFechada() || operadoresPorRodada.containsKey(rodada.getId()))
                .map(rodada -> montarResumo(
                        rodada,
                        operadoresPorRodada.get(rodada.getId()),
                        inventariosPorId.get(rodada.getInventarioId()),
                        usuarioId
                ))
                .filter(resumo -> resumo.getTotalItens() > 0)
                .toList();
    }

    private MinhaContagemResult montarResumo(
            ContagemRodada rodada,
            ContagemOperador operador,
            Inventario inventario,
            UUID usuarioId
    ) {
        List<Contagem> meusItens = contagemRepository.findByRodadaIdAndUsuarioId(rodada.getId(), usuarioId);
        long contados = meusItens.stream().filter(i -> i.getQuantidade() != null).count();

        long disponiveisElegiveis = 0;
        if (!rodada.isFechada()) {
            Map<UUID, Set<UUID>> anteriores = validatorContagem
                    .carregarOperadoresAnterioresPorItem(rodada.getInventarioId(), rodada.getNumeroContagem());
            disponiveisElegiveis = contagemRepository.findByRodadaIdAndUsuarioIdIsNull(rodada.getId()).stream()
                    .filter(c -> !anteriores.getOrDefault(c.getItemInventarioId(), Set.of()).contains(usuarioId))
                    .count();
        }

        long totalVisivel = meusItens.size() + disponiveisElegiveis;
        return new MinhaContagemResult(rodada, operador, inventario, totalVisivel, contados);
    }
}
