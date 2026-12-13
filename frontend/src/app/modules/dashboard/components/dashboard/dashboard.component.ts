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
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.scss'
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
