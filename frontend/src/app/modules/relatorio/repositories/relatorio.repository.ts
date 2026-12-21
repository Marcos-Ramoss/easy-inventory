import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { ConfiguracaoPdfDto, SalvarConfiguracaoPdfPayload } from '../models/relatorio.models';

@Injectable({ providedIn: 'root' })
export class RelatorioRepository {
  private readonly http = inject(HttpClient);

  obterConfiguracaoPdf(clienteId: string): Observable<ConfiguracaoPdfDto> {
    return this.http.get<ConfiguracaoPdfDto>(
      `${environment.apiUrl}/clientes/${clienteId}/configuracao-pdf`
    );
  }

  salvarConfiguracaoPdf(
    clienteId: string,
    payload: SalvarConfiguracaoPdfPayload
  ): Observable<ConfiguracaoPdfDto> {
    return this.http.put<ConfiguracaoPdfDto>(
      `${environment.apiUrl}/clientes/${clienteId}/configuracao-pdf`,
      payload
    );
  }
}
