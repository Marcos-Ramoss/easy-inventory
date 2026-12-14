package com.easyinventory.inventario.application.usecase;

import com.easyinventory.contagem.domain.model.Contagem;
import com.easyinventory.contagem.domain.model.ContagemRodada;
import com.easyinventory.contagem.domain.model.StatusContagemLinha;
import com.easyinventory.contagem.infrastructure.repository.ContagemRepository;
import com.easyinventory.contagem.infrastructure.repository.ContagemRodadaRepository;
import com.easyinventory.inventario.application.result.InventarioComTotalResult;
import com.easyinventory.inventario.application.validator.ValidatorInventario;
import com.easyinventory.inventario.domain.model.Inventario;
import com.easyinventory.inventario.domain.model.ItemInventario;
import com.easyinventory.inventario.infrastructure.repository.InventarioRepository;
import com.easyinventory.inventario.infrastructure.repository.ItemInventarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class LiberarInventarioUseCase {

    private static final short PRIMEIRA_RODADA = 1;

    private final ValidatorInventario validatorInventario;
    private final InventarioRepository inventarioRepository;
    private final ItemInventarioRepository itemInventarioRepository;
    private final ContagemRodadaRepository contagemRodadaRepository;
    private final ContagemRepository contagemRepository;

    public LiberarInventarioUseCase(
            ValidatorInventario validatorInventario,
            InventarioRepository inventarioRepository,
            ItemInventarioRepository itemInventarioRepository,
            ContagemRodadaRepository contagemRodadaRepository,
            ContagemRepository contagemRepository
    ) {
        this.validatorInventario = validatorInventario;
        this.inventarioRepository = inventarioRepository;
        this.itemInventarioRepository = itemInventarioRepository;
        this.contagemRodadaRepository = contagemRodadaRepository;
        this.contagemRepository = contagemRepository;
    }

    @Transactional
    public InventarioComTotalResult executar(UUID inventarioId, UUID usuarioId) {
        Inventario inventario = validatorInventario.validarAcessoInventario(inventarioId, usuarioId);
        validatorInventario.validarLiberacaoParaContagem(inventario);

        OffsetDateTime agora = OffsetDateTime.now();
        inventario.liberarParaContagem(agora);

        List<ItemInventario> itens = itemInventarioRepository.findByInventarioIdOrderByLinhaAsc(inventarioId);
        itens.forEach(ItemInventario::iniciarPrimeiraRodada);
        itemInventarioRepository.saveAll(itens);

        ContagemRodada rodada1 = contagemRodadaRepository.save(new ContagemRodada(
                UUID.randomUUID(),
                inventarioId,
                PRIMEIRA_RODADA,
                false,
                agora,
                null,
                null
        ));

        List<Contagem> linhasRodada = itens.stream()
                .map(item -> new Contagem(
                        UUID.randomUUID(),
                        item.getId(),
                        inventarioId,
                        rodada1.getId(),
                        PRIMEIRA_RODADA,
                        null,
                        StatusContagemLinha.PENDENTE
                ))
                .toList();
        contagemRepository.saveAll(linhasRodada);

        Inventario salvo = inventarioRepository.save(inventario);
        return new InventarioComTotalResult(salvo, itens.size());
    }
}
