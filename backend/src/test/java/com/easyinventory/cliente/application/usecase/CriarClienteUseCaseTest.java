package com.easyinventory.cliente.application.usecase;

import com.easyinventory.auth.infrastructure.repository.UsuarioRepository;
import com.easyinventory.cliente.application.command.CriarClienteCommand;
import com.easyinventory.cliente.application.validator.ValidatorCliente;
import com.easyinventory.cliente.domain.exception.CnpjJaCadastradoException;
import com.easyinventory.cliente.domain.model.Cliente;
import com.easyinventory.cliente.infrastructure.repository.ClienteRepository;
import com.easyinventory.inventario.infrastructure.repository.InventarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CriarClienteUseCaseTest {

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private InventarioRepository inventarioRepository;

    private CriarClienteUseCase useCase;

    @BeforeEach
    void setUp() {
        ValidatorCliente validatorCliente = new ValidatorCliente(
                clienteRepository, usuarioRepository, inventarioRepository
        );
        useCase = new CriarClienteUseCase(clienteRepository, validatorCliente);
    }

    @Test
    void deveCriarClienteComCnpjValidoNormalizado() {
        when(clienteRepository.existsByCnpj("11222333000181")).thenReturn(false);
        when(clienteRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Cliente salvo = useCase.executar(new CriarClienteCommand("Mercadinho", "11.222.333/0001-81"));

        assertEquals("Mercadinho", salvo.getNome());
        assertEquals("11222333000181", salvo.getCnpj());
    }

    @Test
    void deveRejeitarCnpjDuplicado() {
        when(clienteRepository.existsByCnpj("11222333000181")).thenReturn(true);

        assertThrows(
                CnpjJaCadastradoException.class,
                () -> useCase.executar(new CriarClienteCommand("Outro Mercado", "11.222.333/0001-81"))
        );
    }
}
