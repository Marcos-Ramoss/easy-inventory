package com.easyinventory.empresa.application.usecase;

import com.easyinventory.empresa.api.dto.EstoqueResponse;
import com.easyinventory.empresa.application.mapper.EmpresaMapper;
import com.easyinventory.empresa.application.validator.ValidatorEmpresa;
import com.easyinventory.empresa.infrastructure.repository.EstoqueRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ListarEstoquesUseCase {

    private final ValidatorEmpresa validatorEmpresa;
    private final EstoqueRepository estoqueRepository;
    private final EmpresaMapper empresaMapper;

    public ListarEstoquesUseCase(
            ValidatorEmpresa validatorEmpresa,
            EstoqueRepository estoqueRepository,
            EmpresaMapper empresaMapper
    ) {
        this.validatorEmpresa = validatorEmpresa;
        this.estoqueRepository = estoqueRepository;
        this.empresaMapper = empresaMapper;
    }

    @Transactional(readOnly = true)
    public List<EstoqueResponse> executar(UUID empresaId, UUID usuarioId) {
        validatorEmpresa.validarAcessoEmpresa(empresaId, usuarioId);
        return estoqueRepository.findByEmpresaIdOrderByNomeAsc(empresaId).stream()
                .map(empresaMapper::toEstoqueResponse)
                .toList();
    }
}
