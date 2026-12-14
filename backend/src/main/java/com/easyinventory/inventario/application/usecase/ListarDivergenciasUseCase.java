package com.easyinventory.inventario.application.usecase;

import com.easyinventory.auth.domain.model.Usuario;
import com.easyinventory.auth.infrastructure.repository.UsuarioRepository;
import com.easyinventory.contagem.domain.model.Contagem;
import com.easyinventory.contagem.infrastructure.repository.ContagemRepository;
import com.easyinventory.inventario.application.result.DivergenciaItemResult;
import com.easyinventory.inventario.application.validator.ValidatorInventario;
import com.easyinventory.inventario.domain.model.ItemInventario;
import com.easyinventory.inventario.infrastructure.repository.ItemInventarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ListarDivergenciasUseCase {

    private final ValidatorInventario validatorInventario;
    private final ItemInventarioRepository itemInventarioRepository;
    private final ContagemRepository contagemRepository;
    private final UsuarioRepository usuarioRepository;

    public ListarDivergenciasUseCase(
            ValidatorInventario validatorInventario,
            ItemInventarioRepository itemInventarioRepository,
            ContagemRepository contagemRepository,
            UsuarioRepository usuarioRepository
    ) {
        this.validatorInventario = validatorInventario;
        this.itemInventarioRepository = itemInventarioRepository;
        this.contagemRepository = contagemRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public List<DivergenciaItemResult> executar(UUID inventarioId, UUID usuarioId) {
        validatorInventario.validarAcessoInventario(inventarioId, usuarioId);
        List<ItemInventario> itens = itemInventarioRepository.findByInventarioIdOrderByLinhaAsc(inventarioId);
        List<Contagem> contagens = contagemRepository.findByInventarioId(inventarioId);
        Map<UUID, String> nomesUsuarios = carregarNomesUsuarios(contagens);
        Map<UUID, Map<Short, Contagem>> historico = carregarHistorico(contagens);

        return itens.stream()
                .map(item -> mapear(item, historico.getOrDefault(item.getId(), Map.of()), nomesUsuarios))
                .toList();
    }

    private DivergenciaItemResult mapear(
            ItemInventario item,
            Map<Short, Contagem> rodadas,
            Map<UUID, String> nomesUsuarios
    ) {
        Integer diferenca = item.getQuantidadeValidada() != null
                ? item.getQuantidadeValidada() - item.getQuantidadeSistema()
                : null;
        Contagem r1 = rodadas.get((short) 1);
        Contagem r2 = rodadas.get((short) 2);
        Contagem r3 = rodadas.get((short) 3);

        return new DivergenciaItemResult(
                item,
                r1 != null ? r1.getQuantidade() : null,
                nomeOperador(r1, nomesUsuarios),
                r2 != null ? r2.getQuantidade() : null,
                nomeOperador(r2, nomesUsuarios),
                r3 != null ? r3.getQuantidade() : null,
                nomeOperador(r3, nomesUsuarios),
                diferenca
        );
    }

    private String nomeOperador(Contagem contagem, Map<UUID, String> nomesUsuarios) {
        if (contagem == null || contagem.getUsuarioId() == null) {
            return null;
        }
        return nomesUsuarios.get(contagem.getUsuarioId());
    }

    private Map<UUID, String> carregarNomesUsuarios(List<Contagem> contagens) {
        Set<UUID> ids = contagens.stream()
                .map(Contagem::getUsuarioId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        if (ids.isEmpty()) {
            return Map.of();
        }
        return usuarioRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(Usuario::getId, Usuario::getNome));
    }

    private Map<UUID, Map<Short, Contagem>> carregarHistorico(List<Contagem> contagens) {
        Map<UUID, Map<Short, Contagem>> historico = new HashMap<>();
        for (Contagem c : contagens) {
            if (c.getQuantidade() != null || c.getUsuarioId() != null) {
                historico.computeIfAbsent(c.getItemInventarioId(), k -> new HashMap<>())
                        .put(c.getNumeroContagem(), c);
            }
        }
        return historico;
    }
}
