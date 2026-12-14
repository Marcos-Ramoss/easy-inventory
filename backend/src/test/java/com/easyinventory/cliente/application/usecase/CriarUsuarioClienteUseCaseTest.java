package com.easyinventory.cliente.application.usecase;

import com.easyinventory.auth.domain.model.PerfilUsuario;
import com.easyinventory.auth.domain.model.Usuario;
import com.easyinventory.auth.infrastructure.repository.UsuarioRepository;
import com.easyinventory.cliente.application.command.CriarUsuarioClienteCommand;
import com.easyinventory.cliente.application.validator.ValidatorCliente;
import com.easyinventory.cliente.domain.exception.CpfInvalidoException;
import com.easyinventory.cliente.domain.exception.UsuarioJaCadastradoException;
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
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CriarUsuarioClienteUseCaseTest {

    @Mock
    private ValidatorCliente validatorCliente;

    @Mock
    private UsuarioRepository usuarioRepository;

    private CriarUsuarioClienteUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new CriarUsuarioClienteUseCase(
                validatorCliente,
                usuarioRepository,
                new BCryptPasswordEncoder()
        );
    }

    @Test
    void deveCriarUsuarioVinculadoAoCliente() {
        UUID clienteId = UUID.randomUUID();
        UUID solicitanteId = UUID.randomUUID();
        CriarUsuarioClienteCommand command = new CriarUsuarioClienteCommand(
                clienteId, "João Silva", "52998224725", "joao@empresa.com",
                "Senha@123", PerfilUsuario.OPERADOR, solicitanteId
        );

        when(usuarioRepository.findByEmailIgnoreCase("joao@empresa.com")).thenReturn(Optional.empty());
        when(usuarioRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Usuario usuario = useCase.executar(command);

        assertEquals("João Silva", usuario.getNome());
        assertEquals("joao@empresa.com", usuario.getEmail());
        assertEquals(PerfilUsuario.OPERADOR, usuario.getPerfil());
    }

    @Test
    void deveLancarExcecaoQuandoEmailJaExistir() {
        UUID clienteId = UUID.randomUUID();
        UUID solicitanteId = UUID.randomUUID();
        Usuario existente = new Usuario(
                UUID.randomUUID(), clienteId, null, "Maria", "maria@empresa.com",
                "hash", PerfilUsuario.OPERADOR, "ATIVO", OffsetDateTime.now(), null, null, null
        );
        CriarUsuarioClienteCommand command = new CriarUsuarioClienteCommand(
                clienteId, "Maria", null, "maria@empresa.com",
                "Senha@123", PerfilUsuario.OPERADOR, solicitanteId
        );

        when(usuarioRepository.findByEmailIgnoreCase("maria@empresa.com")).thenReturn(Optional.of(existente));

        assertThrows(UsuarioJaCadastradoException.class, () -> useCase.executar(command));
    }

    @Test
    void deveRejeitarCpfInvalidoNoDominio() {
        UUID clienteId = UUID.randomUUID();
        UUID solicitanteId = UUID.randomUUID();
        CriarUsuarioClienteCommand command = new CriarUsuarioClienteCommand(
                clienteId, "Pedro", "11111111111", "pedro@empresa.com",
                "Senha@123", PerfilUsuario.OPERADOR, solicitanteId
        );

        when(usuarioRepository.findByEmailIgnoreCase("pedro@empresa.com")).thenReturn(Optional.empty());

        assertThrows(CpfInvalidoException.class, () -> useCase.executar(command));
    }
}
