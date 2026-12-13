package com.easyinventory.empresa.application.usecase;

import com.easyinventory.empresa.api.dto.CriarEstoqueRequest;
import com.easyinventory.empresa.api.dto.EstoqueResponse;
import com.easyinventory.empresa.application.mapper.EmpresaMapper;
import com.easyinventory.empresa.application.validator.ValidatorEmpresa;
import com.easyinventory.empresa.domain.model.Estoque;
import com.easyinventory.empresa.infrastructure.repository.EstoqueRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class CriarEstoqueUseCase {

    private final ValidatorEmpresa validatorEmpresa;
    private final EstoqueRepository estoqueRepository;
    private final EmpresaMapper empresaMapper;

    public CriarEstoqueUseCase(
            ValidatorEmpresa validatorEmpresa,
            EstoqueRepository estoqueRepository,
            EmpresaMapper empresaMapper
    ) {
        this.validatorEmpresa = validatorEmpresa;
        this.estoqueRepository = estoqueRepository;
        this.empresaMapper = empresaMapper;
    }

    @Transactional
    public EstoqueResponse executar(UUID empresaId, CriarEstoqueRequest request, UUID usuarioId) {
        validatorEmpresa.validarAcessoEmpresa(empresaId, usuarioId);

        Estoque estoque = new Estoque(
                UUID.randomUUID(),
                empresaId,
                request.getNome().trim(),
                request.getEndereco() != null ? request.getEndereco().trim() : null
        );
        return empresaMapper.toEstoqueResponse(estoqueRepository.save(estoque));
    }
}
