package com.easyinventory.cliente.application.usecase;

import com.easyinventory.auth.domain.model.PerfilUsuario;
import com.easyinventory.auth.domain.model.Usuario;
import com.easyinventory.auth.infrastructure.repository.UsuarioRepository;
import com.easyinventory.cliente.application.command.AtualizarUsuarioClienteCommand;
import com.easyinventory.cliente.application.validator.ValidatorCliente;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.OffsetDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AtualizarUsuarioClienteUseCaseTest {

    @Mock
    private ValidatorCliente validatorCliente;
    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AtualizarUsuarioClienteUseCase useCase;

    @Test
    void deveAtualizarDadosEInativarUsuario() {
        UUID clienteId = UUID.randomUUID();
        UUID usuarioId = UUID.randomUUID();
        UUID solicitanteId = UUID.randomUUID();
        Usuario usuario = new Usuario(
                usuarioId, clienteId, "12345678909", "Marcos", "marcos@test.com",
                "hash-antigo", PerfilUsuario.OPERADOR, "ATIVO", OffsetDateTime.now(),
                solicitanteId, null, null
        );

        when(validatorCliente.validarUsuarioDoClienteParaEdicao(clienteId, usuarioId)).thenReturn(usuario);
        when(passwordEncoder.encode("nova123")).thenReturn("hash-novo");
        when(usuarioRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        AtualizarUsuarioClienteCommand command = new AtualizarUsuarioClienteCommand(
                clienteId, usuarioId, "Marcos Silva", "12345678909",
                PerfilUsuario.GERENTE, "INATIVO", "nova123", solicitanteId
        );

        Usuario atualizado = useCase.executar(command);

        assertEquals("Marcos Silva", atualizado.getNome());
        assertEquals(PerfilUsuario.GERENTE, atualizado.getPerfil());
        assertEquals("INATIVO", atualizado.getStatus());
        assertEquals("hash-novo", atualizado.getSenhaHash());
        assertFalse(atualizado.isAtivo());
    }
}
