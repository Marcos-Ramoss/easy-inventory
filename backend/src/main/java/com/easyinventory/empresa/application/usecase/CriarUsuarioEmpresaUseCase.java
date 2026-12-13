package com.easyinventory.empresa.application.usecase;

import com.easyinventory.auth.domain.model.Usuario;
import com.easyinventory.auth.infrastructure.repository.UsuarioRepository;
import com.easyinventory.empresa.api.dto.CriarUsuarioEmpresaRequest;
import com.easyinventory.empresa.api.dto.UsuarioEmpresaResponse;
import com.easyinventory.empresa.application.mapper.EmpresaMapper;
import com.easyinventory.empresa.application.validator.ValidatorEmpresa;
import com.easyinventory.empresa.domain.exception.UsuarioJaCadastradoException;
import com.easyinventory.empresa.domain.model.EmpresaUsuario;
import com.easyinventory.empresa.infrastructure.repository.EmpresaUsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.UUID;

@Service
public class CriarUsuarioEmpresaUseCase {

    private static final String STATUS_ATIVO = "ATIVO";

    private final ValidatorEmpresa validatorEmpresa;
    private final UsuarioRepository usuarioRepository;
    private final EmpresaUsuarioRepository empresaUsuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmpresaMapper empresaMapper;

    public CriarUsuarioEmpresaUseCase(
            ValidatorEmpresa validatorEmpresa,
            UsuarioRepository usuarioRepository,
            EmpresaUsuarioRepository empresaUsuarioRepository,
            PasswordEncoder passwordEncoder,
            EmpresaMapper empresaMapper
    ) {
        this.validatorEmpresa = validatorEmpresa;
        this.usuarioRepository = usuarioRepository;
        this.empresaUsuarioRepository = empresaUsuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.empresaMapper = empresaMapper;
    }

    @Transactional
    public UsuarioEmpresaResponse executar(UUID empresaId, CriarUsuarioEmpresaRequest request, UUID solicitanteId) {
        validatorEmpresa.validarAcessoEmpresa(empresaId, solicitanteId);

        String emailNormalizado = request.getEmail().trim().toLowerCase();
        if (usuarioRepository.findByEmailIgnoreCase(emailNormalizado).isPresent()) {
            throw new UsuarioJaCadastradoException("Já existe um usuário cadastrado com este e-mail.");
        }

        Usuario usuario = usuarioRepository.save(new Usuario(
                UUID.randomUUID(),
                request.getNome().trim(),
                emailNormalizado,
                passwordEncoder.encode(request.getSenha()),
                request.getPerfil(),
                STATUS_ATIVO,
                OffsetDateTime.now()
        ));

        empresaUsuarioRepository.save(new EmpresaUsuario(
                UUID.randomUUID(),
                empresaId,
                usuario.getId(),
                request.getPerfil()
        ));

        return empresaMapper.toUsuarioEmpresaResponse(usuario, request.getPerfil());
    }
}
