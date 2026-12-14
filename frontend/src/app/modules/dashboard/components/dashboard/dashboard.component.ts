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
import { ClienteDto } from '../../../cliente/models/cliente.models';
import { ClienteService } from '../../../cliente/services/cliente.service';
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
  private readonly clienteService = inject(ClienteService);
  private readonly dashboardService = inject(DashboardService);

  readonly clientes = signal<ClienteDto[]>([]);
  readonly resumo = signal<DashboardResumoDto | null>(null);
  readonly carregando = signal(true);
  readonly erro = signal<string | null>(null);

  clienteSelecionadoId: string | null = null;

  ngOnInit(): void {
    this.clienteService.listar().subscribe({
      next: (lista) => {
        this.clientes.set(lista);
        if (lista.length > 0) {
          this.clienteSelecionadoId = lista[0].id;
          this.carregarResumo(lista[0].id);
        } else {
          this.carregando.set(false);
        }
      },
      error: () => {
        this.carregando.set(false);
        this.erro.set('Não foi possível carregar os clientes.');
      }
    });
  }

  carregarResumo(clienteId: string): void {
    this.carregando.set(true);
    this.erro.set(null);

    this.dashboardService.obterResumo(clienteId).subscribe({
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
