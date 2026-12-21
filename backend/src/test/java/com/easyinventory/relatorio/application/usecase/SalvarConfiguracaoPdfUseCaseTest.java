package com.easyinventory.relatorio.application.usecase;

import com.easyinventory.cliente.application.validator.ValidatorCliente;
import com.easyinventory.relatorio.application.command.SalvarConfiguracaoPdfCommand;
import com.easyinventory.relatorio.domain.model.ConfiguracaoPdfCliente;
import com.easyinventory.relatorio.infrastructure.repository.ConfiguracaoPdfClienteRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SalvarConfiguracaoPdfUseCaseTest {

    @Mock
    private ValidatorCliente validatorCliente;
    @Mock
    private ConfiguracaoPdfClienteRepository repository;

    @InjectMocks
    private SalvarConfiguracaoPdfUseCase useCase;

    @Test
    void deveSalvarConfiguracaoPdfComCorNormalizada() {
        UUID clienteId = UUID.randomUUID();
        UUID usuarioId = UUID.randomUUID();

        when(repository.findByClienteId(clienteId)).thenReturn(Optional.empty());
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        SalvarConfiguracaoPdfCommand command = new SalvarConfiguracaoPdfCommand(
                clienteId, "#2563eb", "Relatório Oficial", "Auditoria", "Rodapé",
                "Gerente Loja", "Conferente", true, null, usuarioId
        );

        ConfiguracaoPdfCliente salvo = useCase.executar(command);

        assertEquals("#2563EB", salvo.getCorPrimaria());
        assertEquals("Relatório Oficial", salvo.getTituloRelatorio());
        assertEquals("Gerente Loja", salvo.getAssinatura1Label());
    }

    @Test
    void deveRejeitarCorInvalida() {
        UUID clienteId = UUID.randomUUID();
        UUID usuarioId = UUID.randomUUID();
        when(repository.findByClienteId(clienteId)).thenReturn(Optional.empty());

        SalvarConfiguracaoPdfCommand command = new SalvarConfiguracaoPdfCommand(
                clienteId, "azul", "Título", null, null, "Ass1", "Ass2", true, null, usuarioId
        );

        assertThrows(IllegalArgumentException.class, () -> useCase.executar(command));
    }
}
