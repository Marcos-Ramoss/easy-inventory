import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { PaginaDto } from '../../../shared/models/pagina.models';
import {
  CriarInventarioPayload,
  DivergenciaItemDto,
  DivergenciasPaginadasDto,
  FiltroDivergenciasParams,
  HistoricoMovimentoItemDto,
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

  listarPaginado(
    clienteId: string,
    busca?: string,
    status?: string | null,
    page = 0,
    size = 10
  ): Observable<PaginaDto<InventarioDto>> {
    let params = new HttpParams()
      .set('clienteId', clienteId)
      .set('page', String(page))
      .set('size', String(size));
    if (busca && busca.trim()) params = params.set('busca', busca.trim());
    if (status && status.trim()) params = params.set('status', status.trim());
    return this.http.get<PaginaDto<InventarioDto>>(`${this.baseUrl}/paginado`, { params });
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

  listarDivergenciasPaginado(
    inventarioId: string,
    filtros: FiltroDivergenciasParams
  ): Observable<DivergenciasPaginadasDto> {
    let params = new HttpParams()
      .set('page', String(filtros.page ?? 0))
      .set('size', String(filtros.size ?? 15))
      .set('somenteDivergencias', String(filtros.somenteDivergencias ?? false));

    if (filtros.busca && filtros.busca.trim()) {
      params = params.set('busca', filtros.busca.trim());
    }
    if (filtros.operador && filtros.operador.trim()) {
      params = params.set('operador', filtros.operador.trim());
    }

    return this.http.get<DivergenciasPaginadasDto>(
      `${this.baseUrl}/${inventarioId}/divergencias/paginado`,
      { params }
    );
  }

  listarHistoricoItem(inventarioId: string, itemId: string): Observable<HistoricoMovimentoItemDto[]> {
    return this.http.get<HistoricoMovimentoItemDto[]>(
      `${this.baseUrl}/${inventarioId}/itens/${itemId}/historico`
    );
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

  exportarRelatorioPdf(inventarioId: string): Observable<Blob> {
    return this.http.get(`${this.baseUrl}/${inventarioId}/relatorios/resultado.pdf`, {
      responseType: 'blob'
    });
  }

  baixarModeloPlanilha(): Observable<Blob> {
    return this.http.get(`${environment.apiUrl}/importacoes/modelo.xlsx`, {
      responseType: 'blob'
    });
  }
}
