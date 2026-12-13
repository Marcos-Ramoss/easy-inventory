import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import {
  AtribuicaoDto,
  AtribuirContagemPayload,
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

  atribuir(contagemId: string, payload: AtribuirContagemPayload): Observable<AtribuicaoDto> {
    return this.http.post<AtribuicaoDto>(`${this.baseUrl}/${contagemId}/atribuicoes`, payload);
  }

  atribuirEmLote(contagemId: string, usuarioIds: string[]): Observable<AtribuicaoDto[]> {
    return this.http.post<AtribuicaoDto[]>(`${this.baseUrl}/${contagemId}/atribuicoes/lote`, { usuarioIds });
  }

  minhas(): Observable<MinhaContagemDto[]> {
    return this.http.get<MinhaContagemDto[]>(`${this.baseUrl}/minhas`);
  }

  listarItensCegos(contagemId: string): Observable<ItemContagemCegaDto[]> {
    return this.http.get<ItemContagemCegaDto[]>(`${this.baseUrl}/${contagemId}/itens`);
  }

  registrarMovimento(contagemId: string, payload: RegistrarMovimentoPayload): Observable<MovimentoContagemDto> {
    return this.http.post<MovimentoContagemDto>(`${this.baseUrl}/${contagemId}/movimentos`, payload);
  }

  finalizar(contagemId: string): Observable<FinalizarContagemDto> {
    return this.http.post<FinalizarContagemDto>(`${this.baseUrl}/${contagemId}/finalizar`, {});
  }
}
