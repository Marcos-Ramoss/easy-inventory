package com.easyinventory.empresa.application.usecase;

import com.easyinventory.empresa.api.dto.EmpresaResponse;
import com.easyinventory.empresa.application.mapper.EmpresaMapper;
import com.easyinventory.empresa.domain.model.EmpresaUsuario;
import com.easyinventory.empresa.infrastructure.repository.EmpresaRepository;
import com.easyinventory.empresa.infrastructure.repository.EmpresaUsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ListarMinhasEmpresasUseCase {

    private final EmpresaUsuarioRepository empresaUsuarioRepository;
    private final EmpresaRepository empresaRepository;
    private final EmpresaMapper empresaMapper;

    public ListarMinhasEmpresasUseCase(
            EmpresaUsuarioRepository empresaUsuarioRepository,
            EmpresaRepository empresaRepository,
            EmpresaMapper empresaMapper
    ) {
        this.empresaUsuarioRepository = empresaUsuarioRepository;
        this.empresaRepository = empresaRepository;
        this.empresaMapper = empresaMapper;
    }

    @Transactional(readOnly = true)
    public List<EmpresaResponse> executar(UUID usuarioId) {
        List<UUID> empresaIds = empresaUsuarioRepository.findByUsuarioId(usuarioId).stream()
                .map(EmpresaUsuario::getEmpresaId)
                .toList();
        if (empresaIds.isEmpty()) {
            return List.of();
        }
        return empresaRepository.findAllByIdInOrderByNomeAsc(empresaIds).stream()
                .map(empresaMapper::toResponse)
                .toList();
    }
}
