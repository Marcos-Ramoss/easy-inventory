import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { DashboardResumoDto } from '../models/dashboard.models';
import { DashboardRepository } from '../repositories/dashboard.repository';

@Injectable({ providedIn: 'root' })
export class DashboardService {
  private readonly dashboardRepository = inject(DashboardRepository);

  obterResumo(empresaId: string): Observable<DashboardResumoDto> {
    return this.dashboardRepository.obterResumo(empresaId);
  }
}
