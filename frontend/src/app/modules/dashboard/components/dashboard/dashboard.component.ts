import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CardModule } from 'primeng/card';
import { DropdownModule } from 'primeng/dropdown';
import { MessageModule } from 'primeng/message';
import { ProgressBarModule } from 'primeng/progressbar';
import { SkeletonModule } from 'primeng/skeleton';
import { TableModule } from 'primeng/table';
import { TagModule } from 'primeng/tag';
import { EmpresaDto } from '../../../empresa/models/empresa.models';
import { EmpresaService } from '../../../empresa/services/empresa.service';
import { DashboardResumoDto } from '../../models/dashboard.models';
import { DashboardService } from '../../services/dashboard.service';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    CardModule,
    DropdownModule,
    MessageModule,
    ProgressBarModule,
    SkeletonModule,
    TableModule,
    TagModule
  ],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.scss'
})
export class DashboardComponent implements OnInit {
  private readonly empresaService = inject(EmpresaService);
  private readonly dashboardService = inject(DashboardService);

  readonly empresas = signal<EmpresaDto[]>([]);
  readonly resumo = signal<DashboardResumoDto | null>(null);
  readonly carregando = signal(true);
  readonly erro = signal<string | null>(null);

  empresaSelecionadaId: string | null = null;

  ngOnInit(): void {
    this.empresaService.listarMinhas().subscribe({
      next: (lista) => {
        this.empresas.set(lista);
        if (lista.length > 0) {
          this.empresaSelecionadaId = lista[0].id;
          this.carregarResumo(lista[0].id);
        } else {
          this.carregando.set(false);
        }
      },
      error: () => {
        this.carregando.set(false);
        this.erro.set('Não foi possível carregar as empresas.');
      }
    });
  }

  carregarResumo(empresaId: string): void {
    this.carregando.set(true);
    this.erro.set(null);

    this.dashboardService.obterResumo(empresaId).subscribe({
      next: (res) => {
        this.resumo.set(res);
        this.carregando.set(false);
      },
      error: () => {
        this.carregando.set(false);
        this.erro.set('Não foi possível carregar os indicadores do dashboard.');
      }
    });
  }

  severidade(status: string): 'success' | 'warning' | 'danger' | 'info' {
    switch (status) {
      case 'VALIDADO':
        return 'success';
      case 'RECONTAGEM':
        return 'warning';
      case 'ANALISE_SUPERVISOR':
        return 'danger';
      default:
        return 'info';
    }
  }
}
