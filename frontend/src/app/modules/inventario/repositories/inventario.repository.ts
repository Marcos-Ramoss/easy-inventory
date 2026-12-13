import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import {
  CriarInventarioPayload,
  ImportacaoConfirmacaoDto,
  ImportacaoPreviewDto,
  InventarioDetalheDto,
  InventarioDto
} from '../models/inventario.models';

@Injectable({ providedIn: 'root' })
export class InventarioRepository {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/inventarios`;

  listar(empresaId: string): Observable<InventarioDto[]> {
    return this.http.get<InventarioDto[]>(this.baseUrl, {
      params: { empresaId }
    });
  }

  criar(payload: CriarInventarioPayload): Observable<InventarioDto> {
    return this.http.post<InventarioDto>(this.baseUrl, payload);
  }

  detalhar(id: string): Observable<InventarioDetalheDto> {
    return this.http.get<InventarioDetalheDto>(`${this.baseUrl}/${id}`);
  }

  publicar(id: string): Observable<InventarioDto> {
    return this.http.post<InventarioDto>(`${this.baseUrl}/${id}/publicar`, {});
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
}
