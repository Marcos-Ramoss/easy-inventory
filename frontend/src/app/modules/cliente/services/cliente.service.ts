import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { ClienteDto, CriarUsuarioClientePayload, UsuarioClienteDto } from '../models/cliente.models';
import { ClienteRepository } from '../repositories/cliente.repository';

@Injectable({ providedIn: 'root' })
export class ClienteService {
  private readonly clienteRepository = inject(ClienteRepository);

  listar(): Observable<ClienteDto[]> {
    return this.clienteRepository.listar();
  }

  listarUsuarios(clienteId: string): Observable<UsuarioClienteDto[]> {
    return this.clienteRepository.listarUsuarios(clienteId);
  }

  criarUsuario(clienteId: string, payload: CriarUsuarioClientePayload): Observable<UsuarioClienteDto> {
    return this.clienteRepository.criarUsuario(clienteId, payload);
  }
}
