package com.easyinventory.inventario.application.usecase;

import com.easyinventory.empresa.application.validator.ValidatorEmpresa;
import com.easyinventory.inventario.api.dto.CriarInventarioRequest;
import com.easyinventory.inventario.api.dto.InventarioResponse;
import com.easyinventory.inventario.application.mapper.InventarioMapper;
import com.easyinventory.inventario.domain.model.Inventario;
import com.easyinventory.inventario.domain.model.StatusInventario;
import com.easyinventory.inventario.infrastructure.repository.InventarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.UUID;

@Service
public class CriarInventarioUseCase {

    private final ValidatorEmpresa validatorEmpresa;
    private final InventarioRepository inventarioRepository;
    private final InventarioMapper inventarioMapper;

    public CriarInventarioUseCase(
            ValidatorEmpresa validatorEmpresa,
            InventarioRepository inventarioRepository,
            InventarioMapper inventarioMapper
    ) {
        this.validatorEmpresa = validatorEmpresa;
        this.inventarioRepository = inventarioRepository;
        this.inventarioMapper = inventarioMapper;
    }

    @Transactional
    public InventarioResponse executar(CriarInventarioRequest request, UUID usuarioId) {
        validatorEmpresa.validarAcessoEmpresa(request.getEmpresaId(), usuarioId);
        validatorEmpresa.validarEstoqueDaEmpresa(request.getEstoqueId(), request.getEmpresaId());

        Inventario inventario = new Inventario(
                UUID.randomUUID(),
                request.getEmpresaId(),
                request.getEstoqueId(),
                request.getDescricao().trim(),
                request.getDataReferencia(),
                StatusInventario.RASCUNHO,
                usuarioId,
                OffsetDateTime.now()
        );

        Inventario salvo = inventarioRepository.save(inventario);
        return inventarioMapper.toResponse(salvo, 0L);
    }
}
