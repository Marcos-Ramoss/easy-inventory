package com.easyinventory.inventario.application.usecase;

import com.easyinventory.auth.domain.model.Usuario;
import com.easyinventory.auth.infrastructure.repository.UsuarioRepository;
import com.easyinventory.contagem.domain.model.ContagemMovimento;
import com.easyinventory.contagem.infrastructure.repository.ContagemMovimentoRepository;
import com.easyinventory.inventario.application.result.HistoricoMovimentoItemResult;
import com.easyinventory.inventario.application.validator.ValidatorInventario;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ListarHistoricoItemUseCase {

    private final ValidatorInventario validatorInventario;
    private final ContagemMovimentoRepository contagemMovimentoRepository;
    private final UsuarioRepository usuarioRepository;

    public ListarHistoricoItemUseCase(
            ValidatorInventario validatorInventario,
            ContagemMovimentoRepository contagemMovimentoRepository,
            UsuarioRepository usuarioRepository
    ) {
        this.validatorInventario = validatorInventario;
        this.contagemMovimentoRepository = contagemMovimentoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public List<HistoricoMovimentoItemResult> executar(UUID inventarioId, UUID itemId, UUID usuarioId) {
        validatorInventario.validarAcessoInventario(inventarioId, usuarioId);
        List<ContagemMovimento> movimentos = contagemMovimentoRepository
                .findByInventarioIdAndItemInventarioIdOrderByCriadoEmAsc(inventarioId, itemId);

        Set<UUID> userIds = movimentos.stream()
                .map(ContagemMovimento::getUsuarioId)
                .collect(Collectors.toSet());
        Map<UUID, String> nomes = userIds.isEmpty()
                ? Map.of()
                : usuarioRepository.findAllById(userIds).stream()
                        .collect(Collectors.toMap(Usuario::getId, Usuario::getNome));

        return movimentos.stream()
                .map(m -> new HistoricoMovimentoItemResult(
                        m.getId(),
                        m.getNumeroContagem(),
                        nomes.getOrDefault(m.getUsuarioId(), "Operador"),
                        m.getTipoMovimento().name(),
                        m.getQuantidadeAnterior(),
                        m.getQuantidadeInformada(),
                        m.getQuantidadeNova(),
                        m.getObservacao(),
                        m.getCriadoEm()
                ))
                .toList();
    }
}
