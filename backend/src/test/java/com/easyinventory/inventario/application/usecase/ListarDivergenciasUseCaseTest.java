package com.easyinventory.inventario.application.usecase;

import com.easyinventory.auth.domain.model.PerfilUsuario;
import com.easyinventory.auth.domain.model.Usuario;
import com.easyinventory.auth.infrastructure.repository.UsuarioRepository;
import com.easyinventory.contagem.domain.model.Contagem;
import com.easyinventory.contagem.domain.model.StatusContagemLinha;
import com.easyinventory.contagem.infrastructure.repository.ContagemRepository;
import com.easyinventory.inventario.application.result.DivergenciasPaginadasResult;
import com.easyinventory.inventario.application.validator.ValidatorInventario;
import com.easyinventory.inventario.domain.model.ItemInventario;
import com.easyinventory.inventario.domain.model.StatusInventarioItem;
import com.easyinventory.inventario.infrastructure.repository.ItemInventarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ListarDivergenciasUseCaseTest {

    @Mock
    private ValidatorInventario validatorInventario;
    @Mock
    private ItemInventarioRepository itemInventarioRepository;
    @Mock
    private ContagemRepository contagemRepository;
    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private ListarDivergenciasUseCase useCase;

    @Test
    void deveFiltrarPorBuscaOperadorDivergenciaEPaginar() {
        UUID invId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID marcosId = UUID.randomUUID();
        UUID claudemirId = UUID.randomUUID();

        ItemInventario item1 = new ItemInventario(UUID.randomUUID(), invId, "001", null, "Camiseta", 10, "UN", "A-01", 1, StatusInventarioItem.EM_CONTAGEM);
        item1.validarNaRodada(10, (short) 1);
        ItemInventario item2 = new ItemInventario(UUID.randomUUID(), invId, "002", null, "Bermuda", 12, "UN", "B-02", 2, StatusInventarioItem.EM_CONTAGEM);
        item2.validarNaRodada(10, (short) 2);
        ItemInventario item3 = new ItemInventario(UUID.randomUUID(), invId, "003", null, "Tênis", 30, "UN", "C-01", 3, StatusInventarioItem.EM_CONTAGEM);
        item3.validarNaRodada(30, (short) 1);

        Contagem c1 = new Contagem(UUID.randomUUID(), item1.getId(), invId, UUID.randomUUID(), (short) 1, marcosId, StatusContagemLinha.CONTADO);
        Contagem c2 = new Contagem(UUID.randomUUID(), item2.getId(), invId, UUID.randomUUID(), (short) 1, claudemirId, StatusContagemLinha.CONTADO);
        Contagem c3 = new Contagem(UUID.randomUUID(), item3.getId(), invId, UUID.randomUUID(), (short) 1, marcosId, StatusContagemLinha.CONTADO);

        Usuario marcos = new Usuario(marcosId, UUID.randomUUID(), null, "Marcos", "marcos@test.com", "hash", PerfilUsuario.OPERADOR, "ATIVO", OffsetDateTime.now(), null, null, null);
        Usuario claudemir = new Usuario(claudemirId, UUID.randomUUID(), null, "Claudemir", "claudemir@test.com", "hash", PerfilUsuario.OPERADOR, "ATIVO", OffsetDateTime.now(), null, null, null);

        when(itemInventarioRepository.findByInventarioIdOrderByLinhaAsc(invId)).thenReturn(List.of(item1, item2, item3));
        when(contagemRepository.findByInventarioId(invId)).thenReturn(List.of(c1, c2, c3));
        when(usuarioRepository.findAllById(java.util.Set.of(marcosId, claudemirId))).thenReturn(List.of(marcos, claudemir));

        DivergenciasPaginadasResult pagina = useCase.executarPaginado(invId, userId, null, "Marcos", false, 0, 1);

        assertEquals(2, pagina.getTotalElementos());
        assertEquals(2, pagina.getTotalPaginas());
        assertEquals(1, pagina.getItens().size());
        assertEquals("Camiseta", pagina.getItens().get(0).getItem().getNome());
        assertEquals(3, pagina.getTotalProdutos());
        assertEquals(2, pagina.getTotalSemDivergencia());
        assertEquals(1, pagina.getTotalComDivergencia());

        DivergenciasPaginadasResult apenasDiv = useCase.executarPaginado(invId, userId, "Bermuda", null, true, 0, 15);
        assertEquals(1, apenasDiv.getTotalElementos());
        assertEquals("Bermuda", apenasDiv.getItens().get(0).getItem().getNome());
    }
}
