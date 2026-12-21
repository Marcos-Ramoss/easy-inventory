import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { ConfiguracaoPdfDto, SalvarConfiguracaoPdfPayload } from '../models/relatorio.models';
import { RelatorioRepository } from '../repositories/relatorio.repository';

@Injectable({ providedIn: 'root' })
export class RelatorioService {
  private readonly relatorioRepository = inject(RelatorioRepository);

  obterConfiguracaoPdf(clienteId: string): Observable<ConfiguracaoPdfDto> {
    return this.relatorioRepository.obterConfiguracaoPdf(clienteId);
  }

  salvarConfiguracaoPdf(
    clienteId: string,
    payload: SalvarConfiguracaoPdfPayload
  ): Observable<ConfiguracaoPdfDto> {
    return this.relatorioRepository.salvarConfiguracaoPdf(clienteId, payload);
  }
}
