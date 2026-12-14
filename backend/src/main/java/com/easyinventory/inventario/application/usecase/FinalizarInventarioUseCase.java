package com.easyinventory.inventario.application.usecase;

import com.easyinventory.inventario.application.result.InventarioComTotalResult;
import com.easyinventory.inventario.application.validator.ValidatorInventario;
import com.easyinventory.inventario.domain.exception.InventarioStatusInvalidoException;
import com.easyinventory.inventario.domain.model.Inventario;
import com.easyinventory.inventario.domain.model.ItemInventario;
import com.easyinventory.inventario.domain.model.StatusInventarioItem;
import com.easyinventory.inventario.infrastructure.repository.InventarioRepository;
import com.easyinventory.inventario.infrastructure.repository.ItemInventarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class FinalizarInventarioUseCase {

    private final ValidatorInventario validatorInventario;
    private final InventarioRepository inventarioRepository;
    private final ItemInventarioRepository itemInventarioRepository;

    public FinalizarInventarioUseCase(
            ValidatorInventario validatorInventario,
            InventarioRepository inventarioRepository,
            ItemInventarioRepository itemInventarioRepository
    ) {
        this.validatorInventario = validatorInventario;
        this.inventarioRepository = inventarioRepository;
        this.itemInventarioRepository = itemInventarioRepository;
    }

    @Transactional
    public InventarioComTotalResult executar(UUID inventarioId, UUID usuarioId) {
        Inventario inventario = validatorInventario.validarAcessoInventario(inventarioId, usuarioId);

        List<ItemInventario> itens = itemInventarioRepository.findByInventarioIdOrderByLinhaAsc(inventarioId);
        long pendentes = itens.stream().filter(i -> i.getStatus() != StatusInventarioItem.VALIDADO).count();
        if (pendentes > 0) {
            throw new InventarioStatusInvalidoException(
                    "Não é possível finalizar: existem " + pendentes + " item(ns) ainda não validado(s)."
            );
        }

        inventario.finalizar(OffsetDateTime.now());
        Inventario salvo = inventarioRepository.save(inventario);
        return new InventarioComTotalResult(salvo, itens.size());
    }
}
