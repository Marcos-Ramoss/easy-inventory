import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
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
