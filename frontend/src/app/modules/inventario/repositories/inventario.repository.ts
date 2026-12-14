import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import {
  CriarInventarioPayload,
  DivergenciaItemDto,
  ImportacaoConfirmacaoDto,
  ImportacaoPreviewDto,
  InventarioDetalheDto,
  InventarioDto,
  InventarioItemDto,
  ResolverExcecaoPayload
} from '../models/inventario.models';

@Injectable({ providedIn: 'root' })
export class InventarioRepository {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/inventarios`;

  listar(clienteId: string): Observable<InventarioDto[]> {
    return this.http.get<InventarioDto[]>(this.baseUrl, { params: { clienteId } });
  }

  criar(payload: CriarInventarioPayload): Observable<InventarioDto> {
    return this.http.post<InventarioDto>(this.baseUrl, payload);
  }

  detalhar(id: string): Observable<InventarioDetalheDto> {
    return this.http.get<InventarioDetalheDto>(`${this.baseUrl}/${id}`);
  }

  liberarParaContagem(id: string): Observable<InventarioDto> {
    return this.http.post<InventarioDto>(`${this.baseUrl}/${id}/liberar`, {});
  }

  previewImportacao(inventarioId: string, formData: FormData): Observable<ImportacaoPreviewDto> {
    return this.http.post<ImportacaoPreviewDto>(
      `${this.baseUrl}/${inventarioId}/importacoes/preview`,
      formData
    );
  }

  confirmarImportacao(inventarioId: string, formData: FormData): Observable<ImportacaoConfirmacaoDto> {
    return this.http.post<ImportacaoConfirmacaoDto>(
      `${this.baseUrl}/${inventarioId}/importacoes/confirmar`,
      formData
    );
  }

  listarDivergencias(inventarioId: string): Observable<DivergenciaItemDto[]> {
    return this.http.get<DivergenciaItemDto[]>(`${this.baseUrl}/${inventarioId}/divergencias`);
  }

  resolverExcecao(
    inventarioId: string,
    itemId: string,
    payload: ResolverExcecaoPayload
  ): Observable<InventarioItemDto> {
    return this.http.post<InventarioItemDto>(
      `${this.baseUrl}/${inventarioId}/itens/${itemId}/resolver-excecao`,
      payload
    );
  }

  finalizar(inventarioId: string): Observable<InventarioDto> {
    return this.http.post<InventarioDto>(`${this.baseUrl}/${inventarioId}/finalizar`, {});
  }

  exportarRelatorioXlsx(inventarioId: string): Observable<Blob> {
    return this.http.get(`${this.baseUrl}/${inventarioId}/relatorios/resultado.xlsx`, {
      responseType: 'blob'
    });
  }
}
