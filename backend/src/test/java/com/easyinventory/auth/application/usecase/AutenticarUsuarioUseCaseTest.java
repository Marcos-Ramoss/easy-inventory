package com.easyinventory.auth.application.usecase;

import com.easyinventory.auth.api.dto.LoginRequest;
import com.easyinventory.auth.api.dto.LoginResponse;
import com.easyinventory.auth.application.mapper.UsuarioMapper;
import com.easyinventory.auth.application.validator.ValidatorAuth;
import com.easyinventory.auth.domain.exception.CredenciaisInvalidasException;
import com.easyinventory.auth.domain.model.PerfilUsuario;
import com.easyinventory.auth.domain.model.Usuario;
import com.easyinventory.auth.infrastructure.repository.UsuarioRepository;
import com.easyinventory.auth.infrastructure.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AutenticarUsuarioUseCaseTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    private PasswordEncoder passwordEncoder;
    private AutenticarUsuarioUseCase useCase;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
        ValidatorAuth validatorAuth = new ValidatorAuth(passwordEncoder);
        JwtService jwtService = new JwtService("test-secret-key-with-at-least-256-bits-for-hmac-sha256-signing", 3600000L);
        UsuarioMapper mapper = new UsuarioMapper();
        useCase = new AutenticarUsuarioUseCase(usuarioRepository, validatorAuth, jwtService, mapper);
    }

    @Test
    void deveAutenticarUsuarioAtivoComSenhaCorreta() {
        Usuario usuario = new Usuario(
                UUID.randomUUID(),
                "Admin",
                "admin@empresa.com",
                passwordEncoder.encode("Senha@123"),
                PerfilUsuario.ADMIN,
                "ATIVO",
                OffsetDateTime.now()
        );
        when(usuarioRepository.findByEmailIgnoreCase("admin@empresa.com")).thenReturn(Optional.of(usuario));

        LoginResponse response = useCase.executar(new LoginRequest("admin@empresa.com", "Senha@123"));

        assertNotNull(response.getToken());
        assertEquals("Bearer", response.getTipo());
        assertEquals("ADMIN", response.getUsuario().getPerfil());
    }

    @Test
    void deveLancarExcecaoQuandoSenhaForInvalida() {
        Usuario usuario = new Usuario(
                UUID.randomUUID(),
                "Operador",
                "op@empresa.com",
                passwordEncoder.encode("Senha@123"),
                PerfilUsuario.OPERADOR,
                "ATIVO",
                OffsetDateTime.now()
        );
        when(usuarioRepository.findByEmailIgnoreCase("op@empresa.com")).thenReturn(Optional.of(usuario));

        assertThrows(
                CredenciaisInvalidasException.class,
                () -> useCase.executar(new LoginRequest("op@empresa.com", "Errada"))
        );
    }
}
