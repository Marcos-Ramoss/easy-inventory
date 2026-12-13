package com.easyinventory.contagem.application.mapper;

import com.easyinventory.contagem.api.dto.AtribuicaoResponse;
import com.easyinventory.contagem.api.dto.ContagemEtapaResumoResponse;
import com.easyinventory.contagem.api.dto.ItemContagemCegaResponse;
import com.easyinventory.contagem.api.dto.MinhaContagemResponse;
import com.easyinventory.contagem.api.dto.MovimentoContagemResponse;
import com.easyinventory.contagem.domain.model.Atribuicao;
import com.easyinventory.contagem.domain.model.Contagem;
import com.easyinventory.contagem.domain.model.ContagemItem;
import com.easyinventory.contagem.domain.model.ContagemMovimento;
import com.easyinventory.inventario.domain.model.Inventario;
import com.easyinventory.inventario.domain.model.InventarioItem;
import org.springframework.stereotype.Component;

@Component
public class ContagemMapper {

    public AtribuicaoResponse toAtribuicaoResponse(Atribuicao atribuicao, int totalItensAtribuidos) {
        return new AtribuicaoResponse(
                atribuicao.getId(),
                atribuicao.getContagemId(),
                atribuicao.getUsuarioId(),
                atribuicao.getLocalId(),
                atribuicao.getStatus(),
                totalItensAtribuidos
        );
    }

    public MinhaContagemResponse toMinhaContagemResponse(
            Contagem contagem,
            Atribuicao atribuicao,
            Inventario inventario,
            long totalItens,
            long itensContados
    ) {
        return new MinhaContagemResponse(
                contagem.getId(),
                atribuicao.getId(),
                inventario.getId(),
                inventario.getDescricao(),
                contagem.getNumeroEtapa(),
                contagem.getStatus().name(),
                totalItens,
                itensContados
        );
    }

    public ItemContagemCegaResponse toItemCegoResponse(
            ContagemItem contagemItem,
            InventarioItem inventarioItem,
            String codigoBarras,
            String local
    ) {
        return new ItemContagemCegaResponse(
                contagemItem.getId(),
                codigoBarras,
                inventarioItem.getDescricaoSnapshot(),
                local,
                contagemItem.getQuantidadeContada(),
                contagemItem.getStatus().name(),
                contagemItem.getVersao()
        );
    }

    public MovimentoContagemResponse toMovimentoResponse(
            ContagemMovimento movimento,
            String statusItem,
            boolean idempotenteRepetido
    ) {
        return new MovimentoContagemResponse(
                movimento.getId(),
                movimento.getContagemItemId(),
                movimento.getEventoClienteId(),
                movimento.getQuantidadeAnterior(),
                movimento.getQuantidadeNova(),
                statusItem,
                idempotenteRepetido
        );
    }

    public ContagemEtapaResumoResponse toEtapaResumoResponse(
            Contagem contagem,
            int totalItens,
            int itensContados,
            int itensAtribuidos
    ) {
        return new ContagemEtapaResumoResponse(
                contagem.getId(),
                contagem.getInventarioId(),
                contagem.getNumeroEtapa(),
                contagem.getStatus().name(),
                totalItens,
                itensContados,
                itensAtribuidos
        );
    }
}
