package com.easyinventory.inventario.application.validator;

import com.easyinventory.cliente.application.validator.ValidatorCliente;
import com.easyinventory.inventario.domain.exception.InventarioNaoEncontradoException;
import com.easyinventory.inventario.domain.exception.InventarioStatusInvalidoException;
import com.easyinventory.inventario.domain.model.Inventario;
import com.easyinventory.inventario.domain.model.StatusInventario;
import com.easyinventory.inventario.infrastructure.repository.InventarioRepository;
import com.easyinventory.inventario.infrastructure.repository.ItemInventarioRepository;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class ValidatorInventario {

    private final InventarioRepository inventarioRepository;
    private final ItemInventarioRepository itemInventarioRepository;
    private final ValidatorCliente validatorCliente;

    public ValidatorInventario(
            InventarioRepository inventarioRepository,
            ItemInventarioRepository itemInventarioRepository,
            ValidatorCliente validatorCliente
    ) {
        this.inventarioRepository = inventarioRepository;
        this.itemInventarioRepository = itemInventarioRepository;
        this.validatorCliente = validatorCliente;
    }

    public Inventario validarAcessoInventario(UUID inventarioId, UUID usuarioId) {
        Inventario inventario = inventarioRepository.findById(inventarioId)
                .orElseThrow(() -> new InventarioNaoEncontradoException("Inventário não encontrado."));
        validatorCliente.validarAcessoCliente(inventario.getClienteId(), usuarioId);
        return inventario;
    }

    public void validarPermiteImportacao(Inventario inventario) {
        if (inventario.getStatus() != StatusInventario.ABERTO) {
            throw new InventarioStatusInvalidoException(
                    "Importação permitida apenas para inventários com status ABERTO."
            );
        }
    }

    public void validarLiberacaoParaContagem(Inventario inventario) {
        if (inventario.getStatus() != StatusInventario.ABERTO) {
            throw new InventarioStatusInvalidoException(
                    "Somente inventários com status ABERTO podem ser liberados para contagem."
            );
        }
        if (itemInventarioRepository.countByInventarioId(inventario.getId()) == 0) {
            throw new InventarioStatusInvalidoException(
                    "Não é possível liberar para contagem um inventário sem itens importados."
            );
        }
    }
}
