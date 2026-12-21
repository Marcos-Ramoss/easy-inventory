import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import {
  CriarInventarioPayload,
  DivergenciaItemDto,
  DivergenciasPaginadasDto,
  FiltroDivergenciasParams,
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
