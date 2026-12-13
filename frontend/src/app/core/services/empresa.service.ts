import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';

export interface EmpresaDto {
  id: string;
  nome: string;
  documento: string | null;
  status: string;
}

export interface EstoqueDto {
  id: string;
  empresaId: string;
  nome: string;
  endereco: string | null;
}

@Injectable({ providedIn: 'root' })
export class EmpresaService {
  private readonly http = inject(HttpClient);

  listarMinhas(): Observable<EmpresaDto[]> {
    return this.http.get<EmpresaDto[]>(`${environment.apiUrl}/empresas`);
  }

  listarEstoques(empresaId: string): Observable<EstoqueDto[]> {
    return this.http.get<EstoqueDto[]>(`${environment.apiUrl}/empresas/${empresaId}/estoques`);
  }
}
