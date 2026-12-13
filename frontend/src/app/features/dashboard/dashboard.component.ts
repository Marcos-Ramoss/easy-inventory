import { Component } from '@angular/core';
import { CardModule } from 'primeng/card';
import { ProgressBarModule } from 'primeng/progressbar';
import { TableModule } from 'primeng/table';
import { TagModule } from 'primeng/tag';

interface ResumoItemDashboard {
  produto: string;
  etapa: string;
  responsavel: string;
  situacao: string;
  severidade: 'success' | 'warning' | 'info';
}

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CardModule, ProgressBarModule, TableModule, TagModule],
  template: `
    <div class="flex flex-column gap-4">
      <div class="flex justify-content-between align-items-center flex-wrap gap-2">
        <div>
          <h2 class="m-0 text-2xl font-bold text-900">Dashboard de Inventário</h2>
          <span class="text-sm text-600">Visão consolidada do ciclo em andamento</span>
        </div>
        <p-tag value="INV-0001 · 2ª contagem" severity="info" />
      </div>

      <div class="grid">
        <div class="col-12 sm:col-6 lg:col-3">
          <p-card styleClass="h-full">
            <span class="text-500 text-sm font-medium">Itens previstos</span>
            <div class="text-3xl font-bold text-900 mt-2">5</div>
          </p-card>
        </div>
        <div class="col-12 sm:col-6 lg:col-3">
          <p-card styleClass="h-full">
            <span class="text-500 text-sm font-medium">Validados</span>
            <div class="text-3xl font-bold text-green-600 mt-2">3</div>
          </p-card>
        </div>
        <div class="col-12 sm:col-6 lg:col-3">
          <p-card styleClass="h-full">
            <span class="text-500 text-sm font-medium">Pendentes</span>
            <div class="text-3xl font-bold text-orange-500 mt-2">2</div>
          </p-card>
        </div>
        <div class="col-12 sm:col-6 lg:col-3">
          <p-card styleClass="h-full">
            <span class="text-500 text-sm font-medium">Progresso</span>
            <div class="text-3xl font-bold text-primary mt-2 mb-2">60%</div>
            <p-progressBar [value]="60" [showValue]="false" styleClass="h-1rem" />
          </p-card>
        </div>
      </div>

      <p-card header="Acompanhamento de Itens">
        <p-table [value]="itensExemplo" [tableStyle]="{ 'min-width': '36rem' }" styleClass="p-datatable-sm">
          <ng-template pTemplate="header">
            <tr>
              <th>Produto</th>
              <th>Etapa</th>
              <th>Responsável</th>
              <th>Situação</th>
            </tr>
          </ng-template>
          <ng-template pTemplate="body" let-item>
            <tr>
              <td class="font-medium">{{ item.produto }}</td>
              <td>{{ item.etapa }}</td>
              <td>{{ item.responsavel }}</td>
              <td><p-tag [value]="item.situacao" [severity]="item.severidade" /></td>
            </tr>
          </ng-template>
        </p-table>
      </p-card>
    </div>
  `
})
export class DashboardComponent {
  readonly itensExemplo: ResumoItemDashboard[] = [
    { produto: 'Calça Jeans', etapa: '1ª Contagem', responsavel: 'Operador A', situacao: 'Validado', severidade: 'success' },
    { produto: 'Bermuda', etapa: '1ª Contagem', responsavel: 'Operador A', situacao: 'Validado', severidade: 'success' },
    { produto: 'Boné', etapa: '1ª Contagem', responsavel: 'Operador A', situacao: 'Validado', severidade: 'success' },
    { produto: 'Camiseta', etapa: '2ª Contagem', responsavel: 'Operador B', situacao: 'Em recontagem', severidade: 'warning' },
    { produto: 'Tênis', etapa: '2ª Contagem', responsavel: 'Operador B', situacao: 'Em recontagem', severidade: 'warning' }
  ];
}
