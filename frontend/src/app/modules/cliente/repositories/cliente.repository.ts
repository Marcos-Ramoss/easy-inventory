import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { ClienteDto, CriarUsuarioClientePayload, UsuarioClienteDto } from '../models/cliente.models';

@Injectable({ providedIn: 'root' })
export class ClienteRepository {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/clientes`;

  listar(): Observable<ClienteDto[]> {
    return this.http.get<ClienteDto[]>(this.baseUrl);
  }

  listarUsuarios(clienteId: string): Observable<UsuarioClienteDto[]> {
    return this.http.get<UsuarioClienteDto[]>(`${this.baseUrl}/${clienteId}/usuarios`);
  }

  criarUsuario(clienteId: string, payload: CriarUsuarioClientePayload): Observable<UsuarioClienteDto> {
    return this.http.post<UsuarioClienteDto>(`${this.baseUrl}/${clienteId}/usuarios`, payload);
  }
}
