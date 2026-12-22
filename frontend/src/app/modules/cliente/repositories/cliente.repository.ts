import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { PaginaDto } from '../../../shared/models/pagina.models';
import {
  AtualizarClientePayload,
  AtualizarUsuarioClientePayload,
  ClienteDto,
  CriarClientePayload,
  CriarUsuarioClientePayload,
  UsuarioClienteDto
} from '../models/cliente.models';

@Injectable({ providedIn: 'root' })
export class ClienteRepository {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/clientes`;

  listar(busca?: string): Observable<ClienteDto[]> {
    let params = new HttpParams();
    if (busca && busca.trim()) {
      params = params.set('busca', busca.trim());
    }
    return this.http.get<ClienteDto[]>(this.baseUrl, { params });
  }

  listarPaginado(busca?: string, page = 0, size = 10): Observable<PaginaDto<ClienteDto>> {
    let params = new HttpParams()
      .set('page', String(page))
      .set('size', String(size));
    if (busca && busca.trim()) {
      params = params.set('busca', busca.trim());
    }
    return this.http.get<PaginaDto<ClienteDto>>(`${this.baseUrl}/paginado`, { params });
  }

  criar(payload: CriarClientePayload): Observable<ClienteDto> {
    return this.http.post<ClienteDto>(this.baseUrl, payload);
  }

  atualizar(clienteId: string, payload: AtualizarClientePayload): Observable<ClienteDto> {
    return this.http.put<ClienteDto>(`${this.baseUrl}/${clienteId}`, payload);
  }

  excluir(clienteId: string): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${clienteId}`);
  }

  listarUsuarios(clienteId: string, busca?: string, status?: string | null): Observable<UsuarioClienteDto[]> {
    let params = new HttpParams();
    if (busca && busca.trim()) {
      params = params.set('busca', busca.trim());
    }
    if (status && status.trim()) {
      params = params.set('status', status.trim());
    }
    return this.http.get<UsuarioClienteDto[]>(`${this.baseUrl}/${clienteId}/usuarios`, { params });
  }

  listarUsuariosPaginado(
    clienteId: string,
    busca?: string,
    status?: string | null,
    page = 0,
    size = 10
  ): Observable<PaginaDto<UsuarioClienteDto>> {
    let params = new HttpParams()
      .set('page', String(page))
      .set('size', String(size));
    if (busca && busca.trim()) {
      params = params.set('busca', busca.trim());
    }
    if (status && status.trim()) {
      params = params.set('status', status.trim());
    }
    return this.http.get<PaginaDto<UsuarioClienteDto>>(`${this.baseUrl}/${clienteId}/usuarios/paginado`, { params });
  }

  criarUsuario(clienteId: string, payload: CriarUsuarioClientePayload): Observable<UsuarioClienteDto> {
    return this.http.post<UsuarioClienteDto>(`${this.baseUrl}/${clienteId}/usuarios`, payload);
  }

  atualizarUsuario(
    clienteId: string,
    usuarioId: string,
    payload: AtualizarUsuarioClientePayload
  ): Observable<UsuarioClienteDto> {
    return this.http.put<UsuarioClienteDto>(`${this.baseUrl}/${clienteId}/usuarios/${usuarioId}`, payload);
  }
}
