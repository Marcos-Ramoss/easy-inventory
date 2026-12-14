package com.easyinventory.inventario.application.usecase;

import com.easyinventory.inventario.application.result.InventarioDetalheResult;
import com.easyinventory.inventario.application.validator.ValidatorInventario;
import com.easyinventory.inventario.domain.model.Inventario;
import com.easyinventory.inventario.domain.model.ItemInventario;
import com.easyinventory.inventario.infrastructure.repository.ItemInventarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class DetalharInventarioUseCase {

    private final ValidatorInventario validatorInventario;
    private final ItemInventarioRepository itemInventarioRepository;

    public DetalharInventarioUseCase(
            ValidatorInventario validatorInventario,
            ItemInventarioRepository itemInventarioRepository
    ) {
        this.validatorInventario = validatorInventario;
        this.itemInventarioRepository = itemInventarioRepository;
    }

    @Transactional(readOnly = true)
    public InventarioDetalheResult executar(UUID inventarioId, UUID usuarioId) {
        Inventario inventario = validatorInventario.validarAcessoInventario(inventarioId, usuarioId);
        List<ItemInventario> itens = itemInventarioRepository.findByInventarioIdOrderByLinhaAsc(inventarioId);
        return new InventarioDetalheResult(inventario, itens);
    }
}
