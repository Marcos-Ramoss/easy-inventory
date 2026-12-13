package com.easyinventory.empresa.application.usecase;

import com.easyinventory.auth.domain.model.PerfilUsuario;
import com.easyinventory.empresa.api.dto.CriarEmpresaRequest;
import com.easyinventory.empresa.api.dto.EmpresaResponse;
import com.easyinventory.empresa.application.mapper.EmpresaMapper;
import com.easyinventory.empresa.domain.model.Empresa;
import com.easyinventory.empresa.domain.model.EmpresaUsuario;
import com.easyinventory.empresa.infrastructure.repository.EmpresaRepository;
import com.easyinventory.empresa.infrastructure.repository.EmpresaUsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.UUID;

@Service
public class CriarEmpresaUseCase {

    private static final String STATUS_ATIVO = "ATIVO";

    private final EmpresaRepository empresaRepository;
    private final EmpresaUsuarioRepository empresaUsuarioRepository;
    private final EmpresaMapper empresaMapper;

    public CriarEmpresaUseCase(
            EmpresaRepository empresaRepository,
            EmpresaUsuarioRepository empresaUsuarioRepository,
            EmpresaMapper empresaMapper
    ) {
        this.empresaRepository = empresaRepository;
        this.empresaUsuarioRepository = empresaUsuarioRepository;
        this.empresaMapper = empresaMapper;
    }

    @Transactional
    public EmpresaResponse executar(CriarEmpresaRequest request, UUID usuarioId) {
        Empresa empresa = new Empresa(
                UUID.randomUUID(),
                request.getNome().trim(),
                request.getDocumento() != null ? request.getDocumento().trim() : null,
                STATUS_ATIVO,
                OffsetDateTime.now()
        );
        Empresa salva = empresaRepository.save(empresa);

        EmpresaUsuario vinculo = new EmpresaUsuario(
                UUID.randomUUID(),
                salva.getId(),
                usuarioId,
                PerfilUsuario.ADMIN
        );
        empresaUsuarioRepository.save(vinculo);

        return empresaMapper.toResponse(salva);
    }
}
