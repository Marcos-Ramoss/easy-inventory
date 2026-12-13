import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { EmpresaDto, EstoqueDto, UsuarioEmpresaDto } from '../models/empresa.models';
import { EmpresaRepository } from '../repositories/empresa.repository';

@Injectable({ providedIn: 'root' })
export class EmpresaService {
  private readonly empresaRepository = inject(EmpresaRepository);

  listarMinhas(): Observable<EmpresaDto[]> {
    return this.empresaRepository.listarMinhas();
  }

  listarEstoques(empresaId: string): Observable<EstoqueDto[]> {
    return this.empresaRepository.listarEstoques(empresaId);
  }

  listarUsuarios(empresaId: string): Observable<UsuarioEmpresaDto[]> {
    return this.empresaRepository.listarUsuarios(empresaId);
  }
}
