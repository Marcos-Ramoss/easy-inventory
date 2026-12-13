import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { CriarUsuarioEmpresaPayload, EmpresaDto, EstoqueDto, UsuarioEmpresaDto } from '../models/empresa.models';

@Injectable({ providedIn: 'root' })
export class EmpresaRepository {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/empresas`;

  listarMinhas(): Observable<EmpresaDto[]> {
    return this.http.get<EmpresaDto[]>(this.baseUrl);
  }

  listarEstoques(empresaId: string): Observable<EstoqueDto[]> {
    return this.http.get<EstoqueDto[]>(`${this.baseUrl}/${empresaId}/estoques`);
  }

  listarUsuarios(empresaId: string): Observable<UsuarioEmpresaDto[]> {
    return this.http.get<UsuarioEmpresaDto[]>(`${this.baseUrl}/${empresaId}/usuarios`);
  }

  criarUsuario(empresaId: string, payload: CriarUsuarioEmpresaPayload): Observable<UsuarioEmpresaDto> {
    return this.http.post<UsuarioEmpresaDto>(`${this.baseUrl}/${empresaId}/usuarios`, payload);
  }
}
