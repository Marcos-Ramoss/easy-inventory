package com.easyinventory.inventario.application.usecase;

import com.easyinventory.auth.domain.model.Usuario;
import com.easyinventory.auth.infrastructure.repository.UsuarioRepository;
import com.easyinventory.contagem.domain.model.Contagem;
import com.easyinventory.contagem.infrastructure.repository.ContagemRepository;
import com.easyinventory.inventario.application.result.DivergenciaItemResult;
import com.easyinventory.inventario.application.result.DivergenciasPaginadasResult;
import com.easyinventory.inventario.application.validator.ValidatorInventario;
import com.easyinventory.inventario.domain.model.ItemInventario;
import com.easyinventory.inventario.domain.model.StatusInventarioItem;
import com.easyinventory.inventario.infrastructure.repository.ItemInventarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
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

    @Transactional(readOnly = true)
    public DivergenciasPaginadasResult executarPaginado(
            UUID inventarioId,
            UUID usuarioId,
            String busca,
            String operador,
            boolean somenteDivergencias,
            int page,
            int size
    ) {
        List<DivergenciaItemResult> todos = executar(inventarioId, usuarioId);
        int paginaSegura = Math.max(0, page);
        int tamanhoSeguro = Math.min(Math.max(1, size), 100);

        long totalProdutos = todos.size();
        long totalSemDivergencia = todos.stream()
                .filter(d -> d.getItem().getStatus() == StatusInventarioItem.VALIDADO
                        && d.getDiferenca() != null && d.getDiferenca() == 0)
                .count();
        long totalComDivergencia = todos.stream()
                .filter(this::temDivergenciaOuRecontagem)
                .count();
        List<String> operadores = extrairOperadoresOrdenados(todos);

        List<DivergenciaItemResult> filtrados = todos.stream()
                .filter(d -> aplicaFiltros(d, busca, operador, somenteDivergencias))
                .toList();

        int totalElementos = filtrados.size();
        int totalPaginas = totalElementos == 0 ? 0 : (int) Math.ceil((double) totalElementos / tamanhoSeguro);
        int inicio = Math.min(paginaSegura * tamanhoSeguro, totalElementos);
        int fim = Math.min(inicio + tamanhoSeguro, totalElementos);

        return new DivergenciasPaginadasResult(
                filtrados.subList(inicio, fim),
                totalElementos,
                totalProdutos,
                totalSemDivergencia,
                totalComDivergencia,
                operadores,
                paginaSegura,
                tamanhoSeguro,
                totalPaginas
        );
    }

    private boolean aplicaFiltros(
            DivergenciaItemResult item,
            String busca,
            String operador,
            boolean somenteDivergencias
    ) {
        if (somenteDivergencias && !temDivergenciaOuRecontagem(item)) {
            return false;
        }
        if (operador != null && !operador.isBlank()) {
            String op = operador.trim();
            boolean participou = op.equals(item.getOperador1())
                    || op.equals(item.getOperador2())
                    || op.equals(item.getOperador3());
            if (!participou) {
                return false;
            }
        }
        if (busca != null && !busca.isBlank()) {
            String termo = busca.trim().toLowerCase();
            ItemInventario invItem = item.getItem();
            boolean bateNome = invItem.getNome() != null && invItem.getNome().toLowerCase().contains(termo);
            boolean bateCodigo = invItem.getCodigo() != null && invItem.getCodigo().toLowerCase().contains(termo);
            boolean bateEndereco = invItem.getEndereco() != null && invItem.getEndereco().toLowerCase().contains(termo);
            return bateNome || bateCodigo || bateEndereco;
        }
        return true;
    }

    private boolean temDivergenciaOuRecontagem(DivergenciaItemResult item) {
        return (item.getDiferenca() != null && item.getDiferenca() != 0)
                || item.getItem().getStatus() == StatusInventarioItem.RECONTAGEM
                || item.getItem().getStatus() == StatusInventarioItem.ANALISE_SUPERVISOR;
    }

    private List<String> extrairOperadoresOrdenados(List<DivergenciaItemResult> itens) {
        Set<String> nomes = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (DivergenciaItemResult item : itens) {
            if (item.getOperador1() != null && !item.getOperador1().isBlank()) nomes.add(item.getOperador1());
            if (item.getOperador2() != null && !item.getOperador2().isBlank()) nomes.add(item.getOperador2());
            if (item.getOperador3() != null && !item.getOperador3().isBlank()) nomes.add(item.getOperador3());
        }
        return List.copyOf(nomes);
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
