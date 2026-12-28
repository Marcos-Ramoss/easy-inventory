import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import {
  AtribuicaoDto,
  ContagemEtapaResumoDto,
  FinalizarContagemDto,
  ItemContagemCegaDto,
  MinhaContagemDto,
  MovimentoContagemDto,
  TipoMovimentoContagem
} from '../models/contagem.models';
import { ContagemRepository } from '../repositories/contagem.repository';

@Injectable({ providedIn: 'root' })
export class ContagemService {
  private readonly contagemRepository = inject(ContagemRepository);

  listarPorInventario(inventarioId: string): Observable<ContagemEtapaResumoDto[]> {
    return this.contagemRepository.listarPorInventario(inventarioId);
  }

  atribuirEmLote(rodadaId: string, usuarioIds: string[]): Observable<AtribuicaoDto[]> {
    return this.contagemRepository.atribuirEmLote(rodadaId, usuarioIds);
  }

  minhas(): Observable<MinhaContagemDto[]> {
    return this.contagemRepository.minhas();
  }

  listarItensCegos(rodadaId: string): Observable<ItemContagemCegaDto[]> {
    return this.contagemRepository.listarItensCegos(rodadaId);
  }

  pegarItem(rodadaId: string, contagemId: string): Observable<ItemContagemCegaDto> {
    return this.contagemRepository.pegarItem(rodadaId, contagemId);
  }

  registrarMovimento(
    rodadaId: string,
    contagemId: string,
    tipo: TipoMovimentoContagem,
    quantidadeDelta: number,
    observacao?: string
  ): Observable<MovimentoContagemDto> {
    return this.contagemRepository.registrarMovimento(rodadaId, {
      eventoClienteId: crypto.randomUUID(),
      contagemId,
      tipo,
      quantidadeDelta,
      observacao
    });
  }

  finalizarOperador(rodadaId: string): Observable<MinhaContagemDto> {
    return this.contagemRepository.finalizarOperador(rodadaId);
  }

  finalizar(rodadaId: string): Observable<FinalizarContagemDto> {
    return this.contagemRepository.finalizar(rodadaId);
  }
}
