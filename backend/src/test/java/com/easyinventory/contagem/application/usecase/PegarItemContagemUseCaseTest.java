package com.easyinventory.contagem.application.usecase;

import com.easyinventory.auth.domain.model.PerfilUsuario;
import com.easyinventory.auth.domain.model.Usuario;
import com.easyinventory.auth.infrastructure.repository.UsuarioRepository;
import com.easyinventory.contagem.application.result.ItemContagemCegaResult;
import com.easyinventory.contagem.application.validator.ValidatorContagem;
import com.easyinventory.contagem.domain.exception.ItemJaAssumidoException;
import com.easyinventory.contagem.domain.exception.OperadorRepetidoNaRecontagemException;
import com.easyinventory.contagem.domain.model.Contagem;
import com.easyinventory.contagem.domain.model.ContagemOperador;
import com.easyinventory.contagem.domain.model.ContagemRodada;
import com.easyinventory.contagem.domain.model.StatusContagemLinha;
import com.easyinventory.contagem.infrastructure.repository.ContagemOperadorRepository;
import com.easyinventory.contagem.infrastructure.repository.ContagemRepository;
import com.easyinventory.contagem.infrastructure.repository.ContagemRodadaRepository;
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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PegarItemContagemUseCaseTest {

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

    private PegarItemContagemUseCase useCase;

    private UUID clienteId;
    private UUID inventarioId;
    private UUID rodadaId;
    private UUID itemInventarioId;
    private UUID contagemId;
    private UUID operadorId;
    private Usuario operador;
    private Inventario inventario;
    private ItemInventario itemInventario;

    @BeforeEach
    void setUp() {
        ValidatorContagem validatorContagem = new ValidatorContagem(
                contagemRodadaRepository,
                contagemOperadorRepository,
                contagemRepository,
                usuarioRepository,
                itemInventarioRepository,
                inventarioRepository
        );
        useCase = new PegarItemContagemUseCase(validatorContagem, contagemRepository, itemInventarioRepository);

        clienteId = UUID.randomUUID();
        inventarioId = UUID.randomUUID();
        rodadaId = UUID.randomUUID();
        itemInventarioId = UUID.randomUUID();
        contagemId = UUID.randomUUID();
        operadorId = UUID.randomUUID();

        operador = new Usuario(
                operadorId, clienteId, null, "Operador Teste", "op@teste.com",
                "hash", PerfilUsuario.OPERADOR, "ATIVO", OffsetDateTime.now(), null, null, null
        );
        inventario = new Inventario(
                inventarioId, clienteId, operadorId, "Inv Teste", LocalDate.now(),
                StatusInventario.EM_CONTAGEM, OffsetDateTime.now()
        );
        itemInventario = new ItemInventario(
                itemInventarioId, inventarioId, "001", null, "Camiseta", 1, "UN", "A-01", 10,
                StatusInventarioItem.EM_CONTAGEM
        );
    }

    @Test
    void deveAssumirItemDisponivelParaOperadorDaMesmaEmpresa() {
        ContagemRodada rodada = new ContagemRodada(rodadaId, inventarioId, (short) 1, false, OffsetDateTime.now(), null, null);
        Contagem contagem = new Contagem(contagemId, itemInventarioId, inventarioId, rodadaId, (short) 1, null, StatusContagemLinha.PENDENTE);

        when(contagemRodadaRepository.findById(rodadaId)).thenReturn(Optional.of(rodada));
        when(usuarioRepository.findById(operadorId)).thenReturn(Optional.of(operador));
        when(inventarioRepository.findById(inventarioId)).thenReturn(Optional.of(inventario));
        when(contagemOperadorRepository.findByRodadaIdAndUsuarioId(rodadaId, operadorId)).thenReturn(Optional.empty());
        when(contagemOperadorRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(contagemRepository.findByIdAndRodadaId(contagemId, rodadaId)).thenReturn(Optional.of(contagem));
        when(contagemRepository.saveAndFlush(any())).thenAnswer(inv -> inv.getArgument(0));
        when(itemInventarioRepository.findById(itemInventarioId)).thenReturn(Optional.of(itemInventario));

        ItemContagemCegaResult result = useCase.executar(rodadaId, contagemId, operadorId);

        assertEquals(operadorId, result.getContagem().getUsuarioId());
        assertFalse(result.isDisponivel());
    }

    @Test
    void deveBloquearQuandoOutroOperadorJaAssumiuItem() {
        UUID outroOperadorId = UUID.randomUUID();
        ContagemRodada rodada = new ContagemRodada(rodadaId, inventarioId, (short) 1, false, OffsetDateTime.now(), null, null);
        Contagem contagem = new Contagem(contagemId, itemInventarioId, inventarioId, rodadaId, (short) 1, outroOperadorId, StatusContagemLinha.PENDENTE);

        when(contagemRodadaRepository.findById(rodadaId)).thenReturn(Optional.of(rodada));
        when(usuarioRepository.findById(operadorId)).thenReturn(Optional.of(operador));
        when(inventarioRepository.findById(inventarioId)).thenReturn(Optional.of(inventario));
        when(contagemOperadorRepository.findByRodadaIdAndUsuarioId(rodadaId, operadorId))
                .thenReturn(Optional.of(new ContagemOperador(UUID.randomUUID(), rodadaId, operadorId, false, null)));
        when(contagemRepository.findByIdAndRodadaId(contagemId, rodadaId)).thenReturn(Optional.of(contagem));

        assertThrows(ItemJaAssumidoException.class, () -> useCase.executar(rodadaId, contagemId, operadorId));
    }

    @Test
    void deveBloquearNaSegundaRodadaQuandoMesmoOperadorContouNaPrimeira() {
        ContagemRodada rodada2 = new ContagemRodada(rodadaId, inventarioId, (short) 2, false, OffsetDateTime.now(), null, null);
        Contagem contagemR2 = new Contagem(contagemId, itemInventarioId, inventarioId, rodadaId, (short) 2, null, StatusContagemLinha.PENDENTE);
        Contagem contagemR1 = new Contagem(UUID.randomUUID(), itemInventarioId, inventarioId, UUID.randomUUID(), (short) 1, operadorId, StatusContagemLinha.CONTADO);

        when(contagemRodadaRepository.findById(rodadaId)).thenReturn(Optional.of(rodada2));
        when(usuarioRepository.findById(operadorId)).thenReturn(Optional.of(operador));
        when(inventarioRepository.findById(inventarioId)).thenReturn(Optional.of(inventario));
        when(contagemOperadorRepository.findByRodadaIdAndUsuarioId(rodadaId, operadorId))
                .thenReturn(Optional.of(new ContagemOperador(UUID.randomUUID(), rodadaId, operadorId, false, null)));
        when(contagemRepository.findByIdAndRodadaId(contagemId, rodadaId)).thenReturn(Optional.of(contagemR2));
        when(contagemRepository.findByInventarioId(inventarioId)).thenReturn(List.of(contagemR1));

        assertThrows(OperadorRepetidoNaRecontagemException.class, () -> useCase.executar(rodadaId, contagemId, operadorId));
    }
}
