import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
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
import { InventarioRepository } from '../repositories/inventario.repository';

@Injectable({ providedIn: 'root' })
export class InventarioService {
  private readonly inventarioRepository = inject(InventarioRepository);

  listar(clienteId: string): Observable<InventarioDto[]> {
    return this.inventarioRepository.listar(clienteId);
  }

  listarPaginado(
    clienteId: string,
    busca?: string,
    status?: string | null,
    page = 0,
    size = 10
  ): Observable<PaginaDto<InventarioDto>> {
    return this.inventarioRepository.listarPaginado(clienteId, busca, status, page, size);
  }

  criar(payload: CriarInventarioPayload): Observable<InventarioDto> {
    return this.inventarioRepository.criar(payload);
  }

  detalhar(id: string): Observable<InventarioDetalheDto> {
    return this.inventarioRepository.detalhar(id);
  }

  liberarParaContagem(id: string): Observable<InventarioDto> {
    return this.inventarioRepository.liberarParaContagem(id);
  }

  previewImportacao(inventarioId: string, arquivo: File): Observable<ImportacaoPreviewDto> {
    const formData = new FormData();
    formData.append('arquivo', arquivo);
    return this.inventarioRepository.previewImportacao(inventarioId, formData);
  }

  confirmarImportacao(inventarioId: string, arquivo: File): Observable<ImportacaoConfirmacaoDto> {
    const formData = new FormData();
    formData.append('arquivo', arquivo);
    return this.inventarioRepository.confirmarImportacao(inventarioId, formData);
  }

  listarDivergencias(inventarioId: string): Observable<DivergenciaItemDto[]> {
    return this.inventarioRepository.listarDivergencias(inventarioId);
  }

  listarDivergenciasPaginado(
    inventarioId: string,
    filtros: FiltroDivergenciasParams
  ): Observable<DivergenciasPaginadasDto> {
    return this.inventarioRepository.listarDivergenciasPaginado(inventarioId, filtros);
  }

  listarHistoricoItem(inventarioId: string, itemId: string): Observable<HistoricoMovimentoItemDto[]> {
    return this.inventarioRepository.listarHistoricoItem(inventarioId, itemId);
  }

  resolverExcecao(
    inventarioId: string,
    itemId: string,
    payload: ResolverExcecaoPayload
  ): Observable<InventarioItemDto> {
    return this.inventarioRepository.resolverExcecao(inventarioId, itemId, payload);
  }

  finalizar(inventarioId: string): Observable<InventarioDto> {
    return this.inventarioRepository.finalizar(inventarioId);
  }

  exportarRelatorioXlsx(inventarioId: string): Observable<Blob> {
    return this.inventarioRepository.exportarRelatorioXlsx(inventarioId);
  }

  exportarRelatorioPdf(inventarioId: string): Observable<Blob> {
    return this.inventarioRepository.exportarRelatorioPdf(inventarioId);
  }

  baixarModeloPlanilha(): Observable<Blob> {
    return this.inventarioRepository.baixarModeloPlanilha();
  }
}
