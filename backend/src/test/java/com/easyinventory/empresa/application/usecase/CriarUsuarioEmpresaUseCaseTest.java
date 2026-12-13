package com.easyinventory.empresa.application.usecase;

import com.easyinventory.auth.domain.model.PerfilUsuario;
import com.easyinventory.auth.domain.model.Usuario;
import com.easyinventory.auth.infrastructure.repository.UsuarioRepository;
import com.easyinventory.empresa.api.dto.CriarUsuarioEmpresaRequest;
import com.easyinventory.empresa.api.dto.UsuarioEmpresaResponse;
import com.easyinventory.empresa.application.mapper.EmpresaMapper;
import com.easyinventory.empresa.application.validator.ValidatorEmpresa;
import com.easyinventory.empresa.domain.exception.UsuarioJaCadastradoException;
import com.easyinventory.empresa.infrastructure.repository.EmpresaUsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CriarUsuarioEmpresaUseCaseTest {

    @Mock
    private ValidatorEmpresa validatorEmpresa;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private EmpresaUsuarioRepository empresaUsuarioRepository;

    private CriarUsuarioEmpresaUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new CriarUsuarioEmpresaUseCase(
                validatorEmpresa,
                usuarioRepository,
                empresaUsuarioRepository,
                new BCryptPasswordEncoder(),
                new EmpresaMapper()
        );
    }

    @Test
    void deveCriarUsuarioEVincularAEmpresa() {
        UUID empresaId = UUID.randomUUID();
        UUID solicitanteId = UUID.randomUUID();
        CriarUsuarioEmpresaRequest request = new CriarUsuarioEmpresaRequest(
                "João Silva", "joao@empresa.com", "Senha@123", PerfilUsuario.OPERADOR
        );

        when(usuarioRepository.findByEmailIgnoreCase("joao@empresa.com")).thenReturn(Optional.empty());
        when(usuarioRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        UsuarioEmpresaResponse response = useCase.executar(empresaId, request, solicitanteId);

        assertEquals("João Silva", response.getNome());
        assertEquals("joao@empresa.com", response.getEmail());
        assertEquals("OPERADOR", response.getPerfil());
        verify(empresaUsuarioRepository).save(any());
    }

    @Test
    void deveLancarExcecaoQuandoEmailJaExistir() {
        UUID empresaId = UUID.randomUUID();
        UUID solicitanteId = UUID.randomUUID();
        Usuario existente = new Usuario(
                UUID.randomUUID(), "Maria", "maria@empresa.com", "hash", PerfilUsuario.OPERADOR, "ATIVO", OffsetDateTime.now()
        );
        CriarUsuarioEmpresaRequest request = new CriarUsuarioEmpresaRequest(
                "Maria", "maria@empresa.com", "Senha@123", PerfilUsuario.OPERADOR
        );

        when(usuarioRepository.findByEmailIgnoreCase("maria@empresa.com")).thenReturn(Optional.of(existente));

        assertThrows(UsuarioJaCadastradoException.class, () -> useCase.executar(empresaId, request, solicitanteId));
    }
}
