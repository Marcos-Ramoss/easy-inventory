package com.easyinventory.inventario.application.usecase;

import com.easyinventory.cliente.application.validator.ValidatorCliente;
import com.easyinventory.inventario.application.command.CriarInventarioCommand;
import com.easyinventory.inventario.application.result.InventarioComTotalResult;
import com.easyinventory.inventario.domain.model.Inventario;
import com.easyinventory.inventario.domain.model.StatusInventario;
import com.easyinventory.inventario.infrastructure.repository.InventarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.UUID;

@Service
public class CriarInventarioUseCase {

    private final ValidatorCliente validatorCliente;
    private final InventarioRepository inventarioRepository;

    public CriarInventarioUseCase(
            ValidatorCliente validatorCliente,
            InventarioRepository inventarioRepository
    ) {
        this.validatorCliente = validatorCliente;
        this.inventarioRepository = inventarioRepository;
    }

    @Transactional
    public InventarioComTotalResult executar(CriarInventarioCommand command) {
        validatorCliente.validarAcessoCliente(command.getClienteId(), command.getUsuarioId());

        Inventario inventario = new Inventario(
                UUID.randomUUID(),
                command.getClienteId(),
                command.getUsuarioId(),
                command.getDescricao(),
                command.getData(),
                StatusInventario.ABERTO,
                OffsetDateTime.now()
        );

        Inventario salvo = inventarioRepository.save(inventario);
        return new InventarioComTotalResult(salvo, 0L);
    }
}
