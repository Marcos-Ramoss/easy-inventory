import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { DashboardResumoDto } from '../models/dashboard.models';

@Injectable({ providedIn: 'root' })
export class DashboardRepository {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/dashboard`;

  obterResumo(clienteId: string): Observable<DashboardResumoDto> {
    return this.http.get<DashboardResumoDto>(this.baseUrl, { params: { clienteId } });
  }
}
