package com.easyinventory.inventario.application.usecase;

import com.easyinventory.cliente.application.validator.ValidatorCliente;
import com.easyinventory.common.application.result.PaginaResult;
import com.easyinventory.inventario.application.result.InventarioComTotalResult;
import com.easyinventory.inventario.infrastructure.repository.InventarioRepository;
import com.easyinventory.inventario.infrastructure.repository.ItemInventarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ListarInventariosUseCase {

    private final ValidatorCliente validatorCliente;
    private final InventarioRepository inventarioRepository;
    private final ItemInventarioRepository itemInventarioRepository;

    public ListarInventariosUseCase(
            ValidatorCliente validatorCliente,
            InventarioRepository inventarioRepository,
            ItemInventarioRepository itemInventarioRepository
    ) {
        this.validatorCliente = validatorCliente;
        this.inventarioRepository = inventarioRepository;
        this.itemInventarioRepository = itemInventarioRepository;
    }

    @Transactional(readOnly = true)
    public List<InventarioComTotalResult> executar(UUID clienteId, UUID usuarioId) {
        validatorCliente.validarAcessoCliente(clienteId, usuarioId);
        return inventarioRepository.findByClienteIdOrderByCriadoEmDesc(clienteId).stream()
                .map(inv -> new InventarioComTotalResult(
                        inv,
                        itemInventarioRepository.countByInventarioId(inv.getId())
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public PaginaResult<InventarioComTotalResult> executarPaginado(
            UUID clienteId,
            UUID usuarioId,
            String busca,
            String status,
            int page,
            int size
    ) {
        List<InventarioComTotalResult> todos = executar(clienteId, usuarioId);
        String termo = busca != null ? busca.trim().toLowerCase() : "";
        String statusFiltro = status != null ? status.trim().toUpperCase() : "";

        List<InventarioComTotalResult> filtrados = todos.stream()
                .filter(r -> statusFiltro.isEmpty() || statusFiltro.equalsIgnoreCase(r.getInventario().getStatus().name()))
                .filter(r -> termo.isEmpty()
                        || (r.getInventario().getDescricao() != null
                                && r.getInventario().getDescricao().toLowerCase().contains(termo)))
                .toList();

        return PaginaResult.paginar(filtrados, page, size);
    }
}
