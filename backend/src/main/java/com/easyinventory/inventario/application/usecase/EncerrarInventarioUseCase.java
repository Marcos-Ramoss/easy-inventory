package com.easyinventory.inventario.application.usecase;

import com.easyinventory.inventario.api.dto.InventarioResponse;
import com.easyinventory.inventario.application.mapper.InventarioMapper;
import com.easyinventory.inventario.application.validator.ValidatorInventario;
import com.easyinventory.inventario.domain.exception.InventarioStatusInvalidoException;
import com.easyinventory.inventario.domain.model.Inventario;
import com.easyinventory.inventario.domain.model.InventarioItem;
import com.easyinventory.inventario.domain.model.StatusInventario;
import com.easyinventory.inventario.domain.model.StatusInventarioItem;
import com.easyinventory.inventario.infrastructure.repository.InventarioItemRepository;
import com.easyinventory.inventario.infrastructure.repository.InventarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class EncerrarInventarioUseCase {

    private final ValidatorInventario validatorInventario;
    private final InventarioRepository inventarioRepository;
    private final InventarioItemRepository inventarioItemRepository;
    private final InventarioMapper inventarioMapper;

    public EncerrarInventarioUseCase(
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
        if (inventario.getStatus() == StatusInventario.ENCERRADO) {
            throw new InventarioStatusInvalidoException("Este inventário já foi encerrado.");
        }

        List<InventarioItem> itens = inventarioItemRepository.findByInventarioIdOrderByDescricaoSnapshotAsc(inventarioId);
        long pendentes = itens.stream().filter(i -> i.getStatus() != StatusInventarioItem.VALIDADO).count();
        if (pendentes > 0) {
            throw new InventarioStatusInvalidoException(
                    "Não é possível encerrar: existem " + pendentes + " item(ns) ainda não validado(s)."
            );
        }

        inventario.encerrar(OffsetDateTime.now());
        Inventario salvo = inventarioRepository.save(inventario);
        return inventarioMapper.toResponse(salvo, itens.size());
    }
}
