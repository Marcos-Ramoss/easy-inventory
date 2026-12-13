package com.easyinventory.inventario.application.usecase;

import com.easyinventory.empresa.application.validator.ValidatorEmpresa;
import com.easyinventory.inventario.api.dto.InventarioResponse;
import com.easyinventory.inventario.application.mapper.InventarioMapper;
import com.easyinventory.inventario.infrastructure.repository.InventarioItemRepository;
import com.easyinventory.inventario.infrastructure.repository.InventarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ListarInventariosUseCase {

    private final ValidatorEmpresa validatorEmpresa;
    private final InventarioRepository inventarioRepository;
    private final InventarioItemRepository inventarioItemRepository;
    private final InventarioMapper inventarioMapper;

    public ListarInventariosUseCase(
            ValidatorEmpresa validatorEmpresa,
            InventarioRepository inventarioRepository,
            InventarioItemRepository inventarioItemRepository,
            InventarioMapper inventarioMapper
    ) {
        this.validatorEmpresa = validatorEmpresa;
        this.inventarioRepository = inventarioRepository;
        this.inventarioItemRepository = inventarioItemRepository;
        this.inventarioMapper = inventarioMapper;
    }

    @Transactional(readOnly = true)
    public List<InventarioResponse> executar(UUID empresaId, UUID usuarioId) {
        validatorEmpresa.validarAcessoEmpresa(empresaId, usuarioId);
        return inventarioRepository.findByEmpresaIdOrderByCriadoEmDesc(empresaId).stream()
                .map(inv -> inventarioMapper.toResponse(inv, inventarioItemRepository.countByInventarioId(inv.getId())))
                .toList();
    }
}
