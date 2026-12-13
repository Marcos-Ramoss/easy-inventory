import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';

export interface InventarioDto {
  id: string;
  empresaId: string;
  estoqueId: string;
  descricao: string;
  dataReferencia: string;
  status: string;
  totalItens: number;
  criadoEm: string;
  publicadoEm: string | null;
}

export interface InventarioItemDto {
  id: string;
  produtoId: string;
  localId: string | null;
  descricaoSnapshot: string;
  quantidadeOriginal: number;
  quantidadeValidada: number | null;
  etapaAtual: number | null;
  etapaValidacao: number | null;
  status: string;
}

export interface InventarioDetalheDto {
  resumo: InventarioDto;
  itens: InventarioItemDto[];
}

export interface CriarInventarioPayload {
  empresaId: string;
  estoqueId: string;
  descricao: string;
  dataReferencia: string;
}

export interface LinhaImportacaoPreviewDto {
  numeroLinha: number;
  codigoBarras: string;
  sku: string;
  produto: string;
  quantidadeEsperada: number | null;
  local: string;
  valida: boolean;
  erro: string | null;
}

export interface ImportacaoPreviewDto {
  inventarioId: string;
  nomeArquivo: string;
  hashArquivo: string;
  totalLinhas: number;
  linhasValidas: number;
  linhasComErro: number;
  linhas: LinhaImportacaoPreviewDto[];
}

export interface ImportacaoConfirmacaoDto {
  importacaoId: string;
  inventarioId: string;
  totalItensImportados: number;
  hashArquivo: string;
  criadoEm: string;
}

@Injectable({ providedIn: 'root' })
export class InventarioService {
  private readonly http = inject(HttpClient);

  listar(empresaId: string): Observable<InventarioDto[]> {
    return this.http.get<InventarioDto[]>(`${environment.apiUrl}/inventarios`, {
      params: { empresaId }
    });
  }

  criar(payload: CriarInventarioPayload): Observable<InventarioDto> {
    return this.http.post<InventarioDto>(`${environment.apiUrl}/inventarios`, payload);
  }

  detalhar(id: string): Observable<InventarioDetalheDto> {
    return this.http.get<InventarioDetalheDto>(`${environment.apiUrl}/inventarios/${id}`);
  }

  publicar(id: string): Observable<InventarioDto> {
    return this.http.post<InventarioDto>(`${environment.apiUrl}/inventarios/${id}/publicar`, {});
  }

  previewImportacao(inventarioId: string, arquivo: File): Observable<ImportacaoPreviewDto> {
    const formData = new FormData();
    formData.append('arquivo', arquivo);
    return this.http.post<ImportacaoPreviewDto>(
      `${environment.apiUrl}/inventarios/${inventarioId}/importacoes/preview`,
      formData
    );
  }

  confirmarImportacao(inventarioId: string, arquivo: File): Observable<ImportacaoConfirmacaoDto> {
    const formData = new FormData();
    formData.append('arquivo', arquivo);
    return this.http.post<ImportacaoConfirmacaoDto>(
      `${environment.apiUrl}/inventarios/${inventarioId}/importacoes/confirmar`,
      formData
    );
  }
}
