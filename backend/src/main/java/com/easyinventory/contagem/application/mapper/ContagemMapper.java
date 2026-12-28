package com.easyinventory.contagem.application.mapper;

import com.easyinventory.contagem.api.dto.AtribuicaoResponse;
import com.easyinventory.contagem.api.dto.AtribuirMultiplosOperadoresRequest;
import com.easyinventory.contagem.api.dto.ContagemEtapaResumoResponse;
import com.easyinventory.contagem.api.dto.FinalizarContagemResponse;
import com.easyinventory.contagem.api.dto.ItemContagemCegaResponse;
import com.easyinventory.contagem.api.dto.MinhaContagemResponse;
import com.easyinventory.contagem.api.dto.MovimentoContagemResponse;
import com.easyinventory.contagem.api.dto.RegistrarMovimentoRequest;
import com.easyinventory.contagem.application.command.AtribuirOperadoresCommand;
import com.easyinventory.contagem.application.command.RegistrarMovimentoCommand;
import com.easyinventory.contagem.application.result.AtribuicaoResult;
import com.easyinventory.contagem.application.result.ContagemEtapaResumoResult;
import com.easyinventory.contagem.application.result.FinalizarContagemResult;
import com.easyinventory.contagem.application.result.ItemContagemCegaResult;
import com.easyinventory.contagem.application.result.MinhaContagemResult;
import com.easyinventory.contagem.application.result.MovimentoContagemResult;
import com.easyinventory.contagem.domain.model.Contagem;
import com.easyinventory.contagem.domain.model.ContagemOperador;
import com.easyinventory.contagem.domain.model.ContagemRodada;
import com.easyinventory.inventario.domain.model.Inventario;
import com.easyinventory.inventario.domain.model.ItemInventario;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class ContagemMapper {

    public AtribuirOperadoresCommand toCommand(
            UUID rodadaId,
            AtribuirMultiplosOperadoresRequest request,
            UUID solicitanteId
    ) {
        return new AtribuirOperadoresCommand(rodadaId, request.getUsuarioIds(), solicitanteId);
    }

    public RegistrarMovimentoCommand toCommand(
            UUID rodadaId,
            RegistrarMovimentoRequest request,
            UUID usuarioId
    ) {
        return new RegistrarMovimentoCommand(
                rodadaId,
                request.getContagemId(),
                request.getTipo(),
                request.getQuantidadeDelta(),
                request.getEventoClienteId(),
                request.getObservacao(),
                usuarioId
        );
    }

    public AtribuicaoResponse toAtribuicaoResponse(AtribuicaoResult result) {
        ContagemOperador operador = result.getOperador();
        return new AtribuicaoResponse(
                operador.getId(),
                operador.getRodadaId(),
                operador.getUsuarioId(),
                result.getTotalItensAtribuidos()
        );
    }

    public MinhaContagemResponse toMinhaContagemResponse(MinhaContagemResult result) {
        ContagemRodada rodada = result.getRodada();
        ContagemOperador operador = result.getOperador();
        Inventario inventario = result.getInventario();
        return new MinhaContagemResponse(
                rodada.getId(),
                inventario.getId(),
                inventario.getDescricao(),
                rodada.getNumeroContagem(),
                rodada.isFechada(),
                operador != null && operador.isFinalizada(),
                result.getTotalItens(),
                result.getItensContados()
        );
    }

    public ItemContagemCegaResponse toItemCegoResponse(ItemContagemCegaResult result) {
        Contagem contagem = result.getContagem();
        ItemInventario item = result.getItem();
        return new ItemContagemCegaResponse(
                contagem.getId(),
                item.getCodigo(),
                item.getNome(),
                item.getUnidadeMedida(),
                item.getEndereco(),
                contagem.getQuantidade(),
                contagem.getStatus().name(),
                contagem.getVersao(),
                result.isDisponivel()
        );
    }

    public MovimentoContagemResponse toMovimentoResponse(MovimentoContagemResult result) {
        Contagem contagem = result.getContagem();
        return new MovimentoContagemResponse(
                contagem.getId(),
                result.getEventoClienteId(),
                result.getQuantidadeAnterior(),
                contagem.getQuantidade(),
                contagem.getStatus().name(),
                result.isIdempotenteRepetido()
        );
    }

    public ContagemEtapaResumoResponse toEtapaResumoResponse(ContagemEtapaResumoResult result) {
        ContagemRodada rodada = result.getRodada();
        return new ContagemEtapaResumoResponse(
                rodada.getId(),
                rodada.getInventarioId(),
                rodada.getNumeroContagem(),
                rodada.isFechada(),
                result.getTotalItens(),
                result.getItensContados(),
                result.getItensAtribuidos()
        );
    }

    public FinalizarContagemResponse toFinalizarContagemResponse(FinalizarContagemResult result) {
        return new FinalizarContagemResponse(
                result.getRodadaId(),
                result.getNumeroContagem(),
                result.getItensValidados(),
                result.getItensParaRecontagem(),
                result.getItensAnaliseSupervisor(),
                result.getProximaRodada()
        );
    }
}
