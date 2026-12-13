package com.easyinventory.empresa.application.usecase;

import com.easyinventory.auth.infrastructure.repository.UsuarioRepository;
import com.easyinventory.empresa.api.dto.UsuarioEmpresaResponse;
import com.easyinventory.empresa.application.validator.ValidatorEmpresa;
import com.easyinventory.empresa.domain.model.EmpresaUsuario;
import com.easyinventory.empresa.infrastructure.repository.EmpresaUsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ListarUsuariosEmpresaUseCase {

    private final ValidatorEmpresa validatorEmpresa;
    private final EmpresaUsuarioRepository empresaUsuarioRepository;
    private final UsuarioRepository usuarioRepository;

    public ListarUsuariosEmpresaUseCase(
            ValidatorEmpresa validatorEmpresa,
            EmpresaUsuarioRepository empresaUsuarioRepository,
            UsuarioRepository usuarioRepository
    ) {
        this.validatorEmpresa = validatorEmpresa;
        this.empresaUsuarioRepository = empresaUsuarioRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public List<UsuarioEmpresaResponse> executar(UUID empresaId, UUID solicitanteId) {
        validatorEmpresa.validarAcessoEmpresa(empresaId, solicitanteId);
        return empresaUsuarioRepository.findByEmpresaId(empresaId).stream()
                .map(this::mapearUsuario)
                .toList();
    }

    private UsuarioEmpresaResponse mapearUsuario(EmpresaUsuario vinculo) {
        return usuarioRepository.findById(vinculo.getUsuarioId())
                .map(u -> new UsuarioEmpresaResponse(u.getId(), u.getNome(), u.getEmail(), vinculo.getPerfil().name()))
                .orElseThrow();
    }
}
