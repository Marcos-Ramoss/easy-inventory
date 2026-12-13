import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import {
  AtribuicaoDto,
  AtribuirContagemPayload,
  ContagemEtapaResumoDto,
  FinalizarContagemDto,
  ItemContagemCegaDto,
  MinhaContagemDto,
  MovimentoContagemDto,
  OrigemMovimentoContagem,
  TipoMovimentoContagem
} from '../models/contagem.models';
import { ContagemRepository } from '../repositories/contagem.repository';

@Injectable({ providedIn: 'root' })
export class ContagemService {
  private readonly contagemRepository = inject(ContagemRepository);

  listarPorInventario(inventarioId: string): Observable<ContagemEtapaResumoDto[]> {
    return this.contagemRepository.listarPorInventario(inventarioId);
  }

  atribuir(contagemId: string, payload: AtribuirContagemPayload): Observable<AtribuicaoDto> {
    return this.contagemRepository.atribuir(contagemId, payload);
  }

  atribuirEmLote(contagemId: string, usuarioIds: string[]): Observable<AtribuicaoDto[]> {
    return this.contagemRepository.atribuirEmLote(contagemId, usuarioIds);
  }

  minhas(): Observable<MinhaContagemDto[]> {
    return this.contagemRepository.minhas();
  }

  listarItensCegos(contagemId: string): Observable<ItemContagemCegaDto[]> {
    return this.contagemRepository.listarItensCegos(contagemId);
  }

  registrarMovimento(
    contagemId: string,
    contagemItemId: string,
    tipo: TipoMovimentoContagem,
    quantidadeDelta: number,
    origem: OrigemMovimentoContagem = 'MANUAL'
  ): Observable<MovimentoContagemDto> {
    return this.contagemRepository.registrarMovimento(contagemId, {
      eventoClienteId: crypto.randomUUID(),
      contagemItemId,
      tipo,
      quantidadeDelta,
      origem
    });
  }

  finalizar(contagemId: string): Observable<FinalizarContagemDto> {
    return this.contagemRepository.finalizar(contagemId);
  }
}
