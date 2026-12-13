package com.easyinventory.inventario.application.usecase;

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

    private final ValidatorInventario validatorInventario;
    private final InventarioRepository inventarioRepository;
    private final InventarioItemRepository inventarioItemRepository;
    private final InventarioMapper inventarioMapper;

    public PublicarInventarioUseCase(
            ValidatorInventario validatorInventario,
            InventarioRepository inventarioRepository,
            InventarioItemRepository inventarioItemRepository,
            InventarioMapper inventarioMapper
    ) {
        this.validatorInventario = validatorInventario;
        this.inventarioRepository = inventarioRepository;
        this.inventarioItemRepository = inventarioItemRepository;
        this.inventarioMapper = inventarioMapper;
    }

    @Transactional
    public InventarioResponse executar(UUID inventarioId, UUID usuarioId) {
        Inventario inventario = validatorInventario.validarAcessoInventario(inventarioId, usuarioId);
        validatorInventario.validarPublicacao(inventario);

        inventario.publicar(OffsetDateTime.now());
        List<InventarioItem> itens = inventarioItemRepository.findByInventarioIdOrderByDescricaoSnapshotAsc(inventarioId);
        itens.forEach(InventarioItem::iniciarPrimeiraEtapa);

        inventarioItemRepository.saveAll(itens);
        Inventario salvo = inventarioRepository.save(inventario);
        return inventarioMapper.toResponse(salvo, itens.size());
    }
}
