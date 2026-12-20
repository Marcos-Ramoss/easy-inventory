import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { MessageService } from 'primeng/api';
import { ButtonModule } from 'primeng/button';
import { CalendarModule } from 'primeng/calendar';
import { CardModule } from 'primeng/card';
import { DialogModule } from 'primeng/dialog';
import { DropdownModule } from 'primeng/dropdown';
import { InputTextModule } from 'primeng/inputtext';
import { TableModule } from 'primeng/table';
import { TagModule } from 'primeng/tag';
import { EmptyStateComponent } from '../../../../shared/components/empty-state/empty-state.component';
import { ClienteDto } from '../../../cliente/models/cliente.models';
import { ClienteService } from '../../../cliente/services/cliente.service';
import { InventarioDto } from '../../models/inventario.models';
import { InventarioService } from '../../services/inventario.service';

@Component({
  selector: 'app-inventarios',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    ReactiveFormsModule,
    CardModule,
    TableModule,
    ButtonModule,
    CalendarModule,
    TagModule,
    DropdownModule,
    DialogModule,
    InputTextModule,
    EmptyStateComponent
  ],
  templateUrl: './inventarios.component.html',
  styleUrl: './inventarios.component.scss'
})
export class InventariosComponent implements OnInit {
  private readonly clienteService = inject(ClienteService);
  private readonly inventarioService = inject(InventarioService);
  private readonly fb = inject(FormBuilder);
  private readonly router = inject(Router);
  private readonly messageService = inject(MessageService);

  readonly clientes = signal<ClienteDto[]>([]);
  readonly inventarios = signal<InventarioDto[]>([]);
  readonly carregando = signal(false);
  readonly salvando = signal(false);

  clienteSelecionadoId: string | null = null;
  modalVisivel = false;

  readonly form = this.fb.nonNullable.group({
    data: [new Date(), Validators.required]
  });

  ngOnInit(): void {
    this.clienteService.listar().subscribe({
      next: (lista) => {
        this.clientes.set(lista);
        if (lista.length > 0) {
          this.clienteSelecionadoId = lista[0].id;
          this.aoSelecionarCliente(lista[0].id);
        }
      },
      error: () =>
        this.messageService.add({
          severity: 'error',
          summary: 'Erro',
          detail: 'Não foi possível carregar os clientes.'
        })
    });
  }

  aoSelecionarCliente(clienteId: string): void {
    this.carregando.set(true);

    this.inventarioService.listar(clienteId).subscribe({
      next: (lista) => {
        this.inventarios.set(lista);
        this.carregando.set(false);
      },
      error: () => {
        this.carregando.set(false);
        this.messageService.add({
          severity: 'error',
          summary: 'Erro',
          detail: 'Erro ao listar inventários.'
        });
      }
    });
  }

  abrirModalNovo(): void {
    this.form.reset({
      data: new Date()
    });
    this.modalVisivel = true;
  }

  criarInventario(): void {
    if (this.form.invalid || !this.clienteSelecionadoId) return;

    this.salvando.set(true);
    const val = this.form.getRawValue();
    this.inventarioService
      .criar({
        clienteId: this.clienteSelecionadoId,
        data: this.formatarDataIso(val.data)
      })
      .subscribe({
        next: (criado) => {
          this.salvando.set(false);
          this.modalVisivel = false;
          this.messageService.add({
            severity: 'success',
            summary: 'Sucesso',
            detail: 'Inventário criado com sucesso.'
          });
          this.abrirDetalhe(criado.id);
        },
        error: (err) => {
          this.salvando.set(false);
          this.messageService.add({
            severity: 'error',
            summary: 'Erro',
            detail: err?.error?.message ?? 'Erro ao criar inventário.'
          });
        }
      });
  }

  abrirDetalhe(id: string): void {
    this.router.navigate(['/inventarios', id]);
  }

  private formatarDataIso(data: Date): string {
    const ano = data.getFullYear();
    const mes = String(data.getMonth() + 1).padStart(2, '0');
    const dia = String(data.getDate()).padStart(2, '0');
    return `${ano}-${mes}-${dia}`;
  }

  severidadeStatus(status: string): 'info' | 'success' | 'warning' | 'danger' {
    switch (status) {
      case 'FINALIZADO':
        return 'success';
      case 'EM_CONTAGEM':
        return 'warning';
      case 'CANCELADO':
        return 'danger';
      default:
        return 'info';
    }
  }
}
