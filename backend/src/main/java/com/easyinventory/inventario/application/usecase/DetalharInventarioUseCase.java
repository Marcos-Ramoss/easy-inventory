package com.easyinventory.inventario.application.usecase;

import com.easyinventory.inventario.api.dto.InventarioDetalheResponse;
import com.easyinventory.inventario.application.mapper.InventarioMapper;
import com.easyinventory.inventario.application.validator.ValidatorInventario;
import com.easyinventory.inventario.domain.model.Inventario;
import com.easyinventory.inventario.domain.model.InventarioItem;
import com.easyinventory.inventario.infrastructure.repository.InventarioItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class DetalharInventarioUseCase {

    private final ValidatorInventario validatorInventario;
    private final InventarioItemRepository inventarioItemRepository;
    private final InventarioMapper inventarioMapper;

    public DetalharInventarioUseCase(
            ValidatorInventario validatorInventario,
            InventarioItemRepository inventarioItemRepository,
            InventarioMapper inventarioMapper
    ) {
        this.validatorInventario = validatorInventario;
        this.inventarioItemRepository = inventarioItemRepository;
        this.inventarioMapper = inventarioMapper;
    }

    @Transactional(readOnly = true)
    public InventarioDetalheResponse executar(UUID inventarioId, UUID usuarioId) {
        Inventario inventario = validatorInventario.validarAcessoInventario(inventarioId, usuarioId);
        List<InventarioItem> itens = inventarioItemRepository.findByInventarioIdOrderByDescricaoSnapshotAsc(inventarioId);
        return inventarioMapper.toDetalheResponse(inventario, itens);
    }
}
