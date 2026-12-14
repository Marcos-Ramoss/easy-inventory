import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import {
  AtualizarClientePayload,
  ClienteDto,
  CriarClientePayload,
  CriarUsuarioClientePayload,
  UsuarioClienteDto
} from '../models/cliente.models';
import { ClienteRepository } from '../repositories/cliente.repository';

@Injectable({ providedIn: 'root' })
export class ClienteService {
  private readonly clienteRepository = inject(ClienteRepository);

  listar(busca?: string): Observable<ClienteDto[]> {
    return this.clienteRepository.listar(busca);
  }

  criar(payload: CriarClientePayload): Observable<ClienteDto> {
    return this.clienteRepository.criar(payload);
  }

  atualizar(clienteId: string, payload: AtualizarClientePayload): Observable<ClienteDto> {
    return this.clienteRepository.atualizar(clienteId, payload);
  }

  excluir(clienteId: string): Observable<void> {
    return this.clienteRepository.excluir(clienteId);
  }

  listarUsuarios(clienteId: string): Observable<UsuarioClienteDto[]> {
    return this.clienteRepository.listarUsuarios(clienteId);
  }

  criarUsuario(clienteId: string, payload: CriarUsuarioClientePayload): Observable<UsuarioClienteDto> {
    return this.clienteRepository.criarUsuario(clienteId, payload);
  }
}
