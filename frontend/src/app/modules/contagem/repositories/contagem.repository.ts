import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import {
  AtribuicaoDto,
  ContagemEtapaResumoDto,
  FinalizarContagemDto,
  ItemContagemCegaDto,
  MinhaContagemDto,
  MovimentoContagemDto,
  RegistrarMovimentoPayload
} from '../models/contagem.models';

@Injectable({ providedIn: 'root' })
export class ContagemRepository {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/contagens`;

  listarPorInventario(inventarioId: string): Observable<ContagemEtapaResumoDto[]> {
    return this.http.get<ContagemEtapaResumoDto[]>(this.baseUrl, {
      params: { inventarioId }
    });
  }

  atribuirEmLote(rodadaId: string, usuarioIds: string[]): Observable<AtribuicaoDto[]> {
    return this.http.post<AtribuicaoDto[]>(`${this.baseUrl}/${rodadaId}/atribuicoes/lote`, { usuarioIds });
  }

  minhas(): Observable<MinhaContagemDto[]> {
    return this.http.get<MinhaContagemDto[]>(`${this.baseUrl}/minhas`);
  }

  listarItensCegos(rodadaId: string): Observable<ItemContagemCegaDto[]> {
    return this.http.get<ItemContagemCegaDto[]>(`${this.baseUrl}/${rodadaId}/itens`);
  }

  pegarItem(rodadaId: string, contagemId: string): Observable<ItemContagemCegaDto> {
    return this.http.post<ItemContagemCegaDto>(`${this.baseUrl}/${rodadaId}/itens/${contagemId}/pegar`, {});
  }

  registrarMovimento(rodadaId: string, payload: RegistrarMovimentoPayload): Observable<MovimentoContagemDto> {
    return this.http.post<MovimentoContagemDto>(`${this.baseUrl}/${rodadaId}/movimentos`, payload);
  }

  finalizarOperador(rodadaId: string): Observable<MinhaContagemDto> {
    return this.http.post<MinhaContagemDto>(`${this.baseUrl}/${rodadaId}/finalizar-operador`, {});
  }

  finalizar(rodadaId: string): Observable<FinalizarContagemDto> {
    return this.http.post<FinalizarContagemDto>(`${this.baseUrl}/${rodadaId}/finalizar`, {});
  }
}
