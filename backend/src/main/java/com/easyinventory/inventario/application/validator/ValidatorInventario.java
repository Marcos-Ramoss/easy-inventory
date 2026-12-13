package com.easyinventory.inventario.application.validator;

import com.easyinventory.empresa.application.validator.ValidatorEmpresa;
import com.easyinventory.inventario.domain.exception.InventarioNaoEncontradoException;
import com.easyinventory.inventario.domain.exception.InventarioStatusInvalidoException;
import com.easyinventory.inventario.domain.model.Inventario;
import com.easyinventory.inventario.domain.model.StatusInventario;
import com.easyinventory.inventario.infrastructure.repository.InventarioItemRepository;
import com.easyinventory.inventario.infrastructure.repository.InventarioRepository;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class ValidatorInventario {

    private final InventarioRepository inventarioRepository;
    private final InventarioItemRepository inventarioItemRepository;
    private final ValidatorEmpresa validatorEmpresa;

    public ValidatorInventario(
            InventarioRepository inventarioRepository,
            InventarioItemRepository inventarioItemRepository,
            ValidatorEmpresa validatorEmpresa
    ) {
        this.inventarioRepository = inventarioRepository;
        this.inventarioItemRepository = inventarioItemRepository;
        this.validatorEmpresa = validatorEmpresa;
    }

    public Inventario validarAcessoInventario(UUID inventarioId, UUID usuarioId) {
        Inventario inventario = inventarioRepository.findById(inventarioId)
                .orElseThrow(() -> new InventarioNaoEncontradoException("Inventário não encontrado."));
        validatorEmpresa.validarAcessoEmpresa(inventario.getEmpresaId(), usuarioId);
        return inventario;
    }

    public void validarPermiteImportacao(Inventario inventario) {
        if (inventario.getStatus() != StatusInventario.RASCUNHO) {
            throw new InventarioStatusInvalidoException(
                    "Importação permitida apenas para inventários em RASCUNHO."
            );
        }
    }

    public void validarPublicacao(Inventario inventario) {
        if (inventario.getStatus() != StatusInventario.RASCUNHO) {
            throw new InventarioStatusInvalidoException(
                    "Somente inventários em RASCUNHO podem ser publicados."
            );
        }
        if (inventarioItemRepository.countByInventarioId(inventario.getId()) == 0) {
            throw new InventarioStatusInvalidoException(
                    "Não é possível publicar um inventário sem itens importados."
            );
        }
    }
}
