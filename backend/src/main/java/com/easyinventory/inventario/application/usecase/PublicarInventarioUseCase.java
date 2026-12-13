package com.easyinventory.inventario.application.usecase;

import com.easyinventory.contagem.domain.model.Contagem;
import com.easyinventory.contagem.domain.model.ContagemItem;
import com.easyinventory.contagem.domain.model.StatusContagem;
import com.easyinventory.contagem.domain.model.StatusContagemItem;
import com.easyinventory.contagem.infrastructure.repository.ContagemItemRepository;
import com.easyinventory.contagem.infrastructure.repository.ContagemRepository;
import com.easyinventory.inventario.api.dto.InventarioResponse;
import com.easyinventory.inventario.application.mapper.InventarioMapper;
import com.easyinventory.inventario.application.validator.ValidatorInventario;
import com.easyinventory.inventario.domain.model.Inventario;
import com.easyinventory.inventario.domain.model.InventarioItem;
import com.easyinventory.inventario.infrastructure.repository.InventarioItemRepository;
import com.easyinventory.inventario.infrastructure.repository.InventarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class PublicarInventarioUseCase {

    private static final short ETAPA_INICIAL = 1;

    private final ValidatorInventario validatorInventario;
    private final InventarioRepository inventarioRepository;
    private final InventarioItemRepository inventarioItemRepository;
    private final ContagemRepository contagemRepository;
    private final ContagemItemRepository contagemItemRepository;
    private final InventarioMapper inventarioMapper;

    public PublicarInventarioUseCase(
            ValidatorInventario validatorInventario,
            InventarioRepository inventarioRepository,
            InventarioItemRepository inventarioItemRepository,
            ContagemRepository contagemRepository,
            ContagemItemRepository contagemItemRepository,
            InventarioMapper inventarioMapper
    ) {
        this.validatorInventario = validatorInventario;
        this.inventarioRepository = inventarioRepository;
        this.inventarioItemRepository = inventarioItemRepository;
        this.contagemRepository = contagemRepository;
        this.contagemItemRepository = contagemItemRepository;
        this.inventarioMapper = inventarioMapper;
    }

    @Transactional
    public InventarioResponse executar(UUID inventarioId, UUID usuarioId) {
        Inventario inventario = validatorInventario.validarAcessoInventario(inventarioId, usuarioId);
        validatorInventario.validarPublicacao(inventario);

        OffsetDateTime agora = OffsetDateTime.now();
        inventario.publicar(agora);

        List<InventarioItem> itens = inventarioItemRepository.findByInventarioIdOrderByDescricaoSnapshotAsc(inventarioId);
        itens.forEach(InventarioItem::iniciarPrimeiraEtapa);
        inventarioItemRepository.saveAll(itens);

        Contagem contagemEtapa1 = contagemRepository.save(new Contagem(
                UUID.randomUUID(),
                inventarioId,
                ETAPA_INICIAL,
                StatusContagem.ABERTA,
                agora
        ));
        List<ContagemItem> contagemItens = itens.stream()
                .map(invItem -> new ContagemItem(
                        UUID.randomUUID(),
                        contagemEtapa1.getId(),
                        invItem.getId(),
                        null,
                        StatusContagemItem.PENDENTE
                ))
                .toList();
        contagemItemRepository.saveAll(contagemItens);

        Inventario salvo = inventarioRepository.save(inventario);
        return inventarioMapper.toResponse(salvo, itens.size());
    }
}
