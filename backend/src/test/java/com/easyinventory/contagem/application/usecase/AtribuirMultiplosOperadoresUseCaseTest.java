package com.easyinventory.contagem.application.usecase;

import com.easyinventory.auth.domain.model.PerfilUsuario;
import com.easyinventory.auth.domain.model.Usuario;
import com.easyinventory.auth.infrastructure.repository.UsuarioRepository;
import com.easyinventory.cliente.application.validator.ValidatorCliente;
import com.easyinventory.contagem.application.command.AtribuirOperadoresCommand;
import com.easyinventory.contagem.application.result.AtribuicaoResult;
import com.easyinventory.contagem.application.validator.ValidatorContagem;
import com.easyinventory.contagem.domain.exception.OperadorRepetidoNaRecontagemException;
import com.easyinventory.contagem.domain.model.Contagem;
import com.easyinventory.contagem.domain.model.ContagemRodada;
import com.easyinventory.contagem.domain.model.StatusContagemLinha;
import com.easyinventory.contagem.infrastructure.repository.ContagemOperadorRepository;
import com.easyinventory.contagem.infrastructure.repository.ContagemRepository;
import com.easyinventory.contagem.infrastructure.repository.ContagemRodadaRepository;
import com.easyinventory.inventario.application.validator.ValidatorInventario;
import com.easyinventory.inventario.domain.model.Inventario;
import com.easyinventory.inventario.domain.model.ItemInventario;
import com.easyinventory.inventario.domain.model.StatusInventario;
import com.easyinventory.inventario.domain.model.StatusInventarioItem;
import com.easyinventory.inventario.infrastructure.repository.InventarioRepository;
import com.easyinventory.inventario.infrastructure.repository.ItemInventarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AtribuirMultiplosOperadoresUseCaseTest {

    @Mock
    private ValidatorInventario validatorInventario;

    @Mock
    private ValidatorCliente validatorCliente;

    @Mock
    private ContagemRodadaRepository contagemRodadaRepository;

    @Mock
    private ContagemOperadorRepository contagemOperadorRepository;

    @Mock
    private ContagemRepository contagemRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private ItemInventarioRepository itemInventarioRepository;

    @Mock
    private InventarioRepository inventarioRepository;

    private AtribuirMultiplosOperadoresUseCase useCase;

    @BeforeEach
    void setUp() {
        ValidatorContagem validatorReal = new ValidatorContagem(
                contagemRodadaRepository,
                contagemOperadorRepository,
                contagemRepository,
                usuarioRepository,
                itemInventarioRepository,
                inventarioRepository
        );
        useCase = new AtribuirMultiplosOperadoresUseCase(
                validatorReal,
                validatorInventario,
                validatorCliente,
                contagemOperadorRepository,
                contagemRepository
        );
    }

    @Test
    void deveDividirItensEquilibradamenteEntreOperadoresSelecionados() {
        UUID rodadaId = UUID.randomUUID();
        UUID inventarioId = UUID.randomUUID();
        UUID clienteId = UUID.randomUUID();
        UUID solicitanteId = UUID.randomUUID();
        UUID joaoId = UUID.randomUUID();
        UUID mariaId = UUID.randomUUID();

        ContagemRodada rodada = new ContagemRodada(rodadaId, inventarioId, (short) 1, false, OffsetDateTime.now(), null, null);
        Inventario inventario = new Inventario(
                inventarioId, clienteId, solicitanteId, "Inv", LocalDate.now(),
                StatusInventario.EM_CONTAGEM, OffsetDateTime.now()
        );
        List<Contagem> itens = List.of(
                novaLinha(rodadaId, inventarioId), novaLinha(rodadaId, inventarioId), novaLinha(rodadaId, inventarioId),
                novaLinha(rodadaId, inventarioId), novaLinha(rodadaId, inventarioId)
        );

        when(contagemRodadaRepository.findById(rodadaId)).thenReturn(Optional.of(rodada));
        when(validatorInventario.validarAcessoInventario(inventarioId, solicitanteId)).thenReturn(inventario);
        when(contagemOperadorRepository.findByRodadaIdAndUsuarioId(any(), any())).thenReturn(Optional.empty());
        when(contagemOperadorRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(contagemRepository.findByRodadaId(rodadaId)).thenReturn(itens);

        List<AtribuicaoResult> respostas = useCase.executar(
                new AtribuirOperadoresCommand(rodadaId, List.of(joaoId, mariaId), solicitanteId)
        );

        assertEquals(2, respostas.size());
        assertEquals(3, respostas.get(0).getTotalItensAtribuidos());
        assertEquals(2, respostas.get(1).getTotalItensAtribuidos());
    }

    @Test
    void deveExibirNomeDoOperadorEItemQuandoRepetirNaRecontagem() {
        UUID rodada2Id = UUID.randomUUID();
        UUID inventarioId = UUID.randomUUID();
        UUID clienteId = UUID.randomUUID();
        UUID solicitanteId = UUID.randomUUID();
        UUID marcosId = UUID.randomUUID();
        UUID bermudaId = UUID.randomUUID();

        ContagemRodada rodada2 = new ContagemRodada(rodada2Id, inventarioId, (short) 2, false, OffsetDateTime.now(), null, null);
        Inventario inventario = new Inventario(
                inventarioId, clienteId, solicitanteId, "Roupas", LocalDate.now(),
                StatusInventario.EM_CONTAGEM, OffsetDateTime.now()
        );
        Contagem linhaBermuda = new Contagem(
                UUID.randomUUID(), bermudaId, inventarioId, rodada2Id, (short) 2, null, StatusContagemLinha.PENDENTE
        );
        ItemInventario itemBermuda = new ItemInventario(
                bermudaId, inventarioId, "001", "BER", "Bermuda", 12, "UN", "B-02", 2, StatusInventarioItem.RECONTAGEM
        );
        Usuario marcos = new Usuario(
                marcosId, clienteId, null, "Marcos", "marcos@empresa.com",
                "hash", PerfilUsuario.OPERADOR, "ATIVO", OffsetDateTime.now(), null, null, null
        );

        Contagem contagemAnteriorMarcos = new Contagem(
                UUID.randomUUID(), bermudaId, inventarioId, UUID.randomUUID(), (short) 1, marcosId, StatusContagemLinha.CONTADO
        );

        when(contagemRodadaRepository.findById(rodada2Id)).thenReturn(Optional.of(rodada2));
        when(validatorInventario.validarAcessoInventario(inventarioId, solicitanteId)).thenReturn(inventario);
        when(contagemRepository.findByRodadaId(rodada2Id)).thenReturn(List.of(linhaBermuda));
        when(contagemRepository.findByInventarioId(inventarioId)).thenReturn(List.of(contagemAnteriorMarcos));
        when(itemInventarioRepository.findById(bermudaId)).thenReturn(Optional.of(itemBermuda));
        when(usuarioRepository.findAllById(List.of(marcosId))).thenReturn(List.of(marcos));

        OperadorRepetidoNaRecontagemException ex = assertThrows(
                OperadorRepetidoNaRecontagemException.class,
                () -> useCase.executar(new AtribuirOperadoresCommand(rodada2Id, List.of(marcosId), solicitanteId))
        );

        assertTrue(ex.getMessage().contains("Marcos"));
        assertTrue(ex.getMessage().contains("Bermuda"));
    }

    private Contagem novaLinha(UUID rodadaId, UUID inventarioId) {
        return new Contagem(UUID.randomUUID(), UUID.randomUUID(), inventarioId, rodadaId, (short) 1, null, StatusContagemLinha.PENDENTE);
    }
}
