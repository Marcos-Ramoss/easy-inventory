package com.easyinventory.auth.application.usecase;

import com.easyinventory.auth.application.command.AutenticarUsuarioCommand;
import com.easyinventory.auth.application.result.ResultadoAutenticacao;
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
        useCase = new AutenticarUsuarioUseCase(usuarioRepository, validatorAuth, jwtService);
    }

    @Test
    void deveAutenticarUsuarioAtivoComSenhaCorreta() {
        Usuario usuario = new Usuario(
                UUID.randomUUID(),
                UUID.randomUUID(),
                null,
                "Admin",
                "admin@empresa.com",
                passwordEncoder.encode("Senha@123"),
                PerfilUsuario.ADMIN,
                "ATIVO",
                OffsetDateTime.now(),
                null,
                null,
                null
        );
        when(usuarioRepository.findByEmailIgnoreCase("admin@empresa.com")).thenReturn(Optional.of(usuario));

        ResultadoAutenticacao resultado = useCase.executar(
                new AutenticarUsuarioCommand("admin@empresa.com", "Senha@123")
        );

        assertNotNull(resultado.getToken());
        assertEquals("ADMIN", resultado.getUsuario().getPerfil().name());
    }

    @Test
    void deveLancarExcecaoQuandoSenhaForInvalida() {
        Usuario usuario = new Usuario(
                UUID.randomUUID(),
                UUID.randomUUID(),
                null,
                "Operador",
                "op@empresa.com",
                passwordEncoder.encode("Senha@123"),
                PerfilUsuario.OPERADOR,
                "ATIVO",
                OffsetDateTime.now(),
                null,
                null,
                null
        );
        when(usuarioRepository.findByEmailIgnoreCase("op@empresa.com")).thenReturn(Optional.of(usuario));

        assertThrows(
                CredenciaisInvalidasException.class,
                () -> useCase.executar(new AutenticarUsuarioCommand("op@empresa.com", "Errada"))
        );
    }
}
