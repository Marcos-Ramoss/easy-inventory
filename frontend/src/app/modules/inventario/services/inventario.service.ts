import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import {
  CriarInventarioPayload,
  ImportacaoConfirmacaoDto,
  ImportacaoPreviewDto,
  InventarioDetalheDto,
  InventarioDto
} from '../models/inventario.models';
import { InventarioRepository } from '../repositories/inventario.repository';

@Injectable({ providedIn: 'root' })
export class InventarioService {
  private readonly inventarioRepository = inject(InventarioRepository);

  listar(empresaId: string): Observable<InventarioDto[]> {
    return this.inventarioRepository.listar(empresaId);
  }

  criar(payload: CriarInventarioPayload): Observable<InventarioDto> {
    return this.inventarioRepository.criar(payload);
  }

  detalhar(id: string): Observable<InventarioDetalheDto> {
    return this.inventarioRepository.detalhar(id);
  }

  publicar(id: string): Observable<InventarioDto> {
    return this.inventarioRepository.publicar(id);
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
}
