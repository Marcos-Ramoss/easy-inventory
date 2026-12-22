import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ConfirmationService, MessageService } from 'primeng/api';
import { ButtonModule } from 'primeng/button';
import { CardModule } from 'primeng/card';
import { ConfirmDialogModule } from 'primeng/confirmdialog';
import { DialogModule } from 'primeng/dialog';
import { DropdownModule } from 'primeng/dropdown';
import { InputMaskModule } from 'primeng/inputmask';
import { InputTextModule } from 'primeng/inputtext';
import { MessageModule } from 'primeng/message';
import { PaginatorModule, PaginatorState } from 'primeng/paginator';
import { SkeletonModule } from 'primeng/skeleton';
import { TableLazyLoadEvent, TableModule } from 'primeng/table';
import { TagModule } from 'primeng/tag';
import { ClienteDto } from '../../models/cliente.models';
import { ClienteService } from '../../services/cliente.service';

@Component({
  selector: 'app-clientes',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    CardModule,
    TableModule,
    ButtonModule,
    ConfirmDialogModule,
    DialogModule,
    DropdownModule,
    InputMaskModule,
    InputTextModule,
    TagModule,
    MessageModule,
    PaginatorModule,
    SkeletonModule
  ],
  providers: [ConfirmationService],
  templateUrl: './clientes.component.html',
  styleUrl: './clientes.component.scss'
})
export class ClientesComponent implements OnInit {
  private readonly clienteService = inject(ClienteService);
  private readonly confirmationService = inject(ConfirmationService);
  private readonly messageService = inject(MessageService);

  readonly clientes = signal<ClienteDto[]>([]);
  readonly carregando = signal(true);
  readonly salvando = signal(false);
  readonly erroModal = signal<string | null>(null);
  readonly editandoId = signal<string | null>(null);
  readonly totalElementos = signal(0);
  readonly page = signal(0);
  readonly rows = signal(10);

  readonly opcoesStatus = [
    { label: 'Ativo', value: 'ATIVO' },
    { label: 'Inativo', value: 'INATIVO' }
  ];

  termoBusca = '';
  modalVisivel = false;
  nome = '';
  cnpj = '';
  status: 'ATIVO' | 'INATIVO' = 'ATIVO';

  ngOnInit(): void {
    this.carregarClientes();
  }

  carregarClientes(): void {
    this.carregando.set(true);

    this.clienteService.listarPaginado(this.termoBusca, this.page(), this.rows()).subscribe({
      next: (res) => {
        this.clientes.set(res.itens);
        this.totalElementos.set(res.totalElementos);
        this.carregando.set(false);
      },
      error: () => {
        this.carregando.set(false);
        this.messageService.add({
          severity: 'error',
          summary: 'Erro',
          detail: 'Não foi possível carregar os clientes.'
        });
      }
    });
  }

  aoPaginar(event: TableLazyLoadEvent): void {
    const rows = event.rows ?? this.rows();
    const first = event.first ?? 0;
    this.rows.set(rows);
    this.page.set(Math.floor(first / rows));
    this.carregarClientes();
  }

  aoPaginarMobile(event: PaginatorState): void {
    this.rows.set(event.rows ?? this.rows());
    this.page.set(event.page ?? 0);
    this.carregarClientes();
  }

  pesquisar(): void {
    this.carregarClientes();
  }

  limparBusca(): void {
    this.termoBusca = '';
    this.carregarClientes();
  }

  abrirModalNovo(): void {
    this.editandoId.set(null);
    this.nome = '';
    this.cnpj = '';
    this.status = 'ATIVO';
    this.erroModal.set(null);
    this.modalVisivel = true;
  }

  abrirModalEditar(cliente: ClienteDto): void {
    this.editandoId.set(cliente.id);
    this.nome = cliente.nome;
    this.cnpj = cliente.cnpj ?? '';
    this.status = cliente.status === 'INATIVO' ? 'INATIVO' : 'ATIVO';
    this.erroModal.set(null);
    this.modalVisivel = true;
  }

  salvarCliente(): void {
    if (!this.nome.trim() || this.salvando()) return;

    this.salvando.set(true);
    this.erroModal.set(null);

    const idEdicao = this.editandoId();
    const nomeLimpo = this.nome.trim();
    const digitosCnpj = this.cnpj.replace(/\D/g, '');
    const cnpjLimpo = digitosCnpj.length > 0 ? digitosCnpj : null;

    if (idEdicao) {
      this.clienteService
        .atualizar(idEdicao, { nome: nomeLimpo, cnpj: cnpjLimpo, status: this.status })
        .subscribe({
          next: (atualizado) => {
            this.salvando.set(false);
            this.modalVisivel = false;
            this.clientes.update((lista) =>
              lista.map((c) => (c.id === atualizado.id ? atualizado : c)).sort((a, b) => a.nome.localeCompare(b.nome))
            );
            this.messageService.add({
              severity: 'success',
              summary: 'Sucesso',
              detail: `Cliente "${atualizado.nome}" atualizado com sucesso.`
            });
          },
          error: (err) => {
            this.salvando.set(false);
            this.erroModal.set(err?.error?.message ?? 'Erro ao atualizar cliente.');
          }
        });
      return;
    }

    this.clienteService.criar({ nome: nomeLimpo, cnpj: cnpjLimpo }).subscribe({
      next: (criado) => {
        this.salvando.set(false);
        this.modalVisivel = false;
        this.clientes.update((lista) => [...lista, criado].sort((a, b) => a.nome.localeCompare(b.nome)));
        this.messageService.add({
          severity: 'success',
          summary: 'Sucesso',
          detail: `Cliente "${criado.nome}" cadastrado com sucesso.`
        });
      },
      error: (err) => {
        this.salvando.set(false);
        this.erroModal.set(err?.error?.message ?? 'Erro ao cadastrar cliente.');
      }
    });
  }

  formatarCnpj(cnpj: string | null): string {
    if (!cnpj) return '—';
    const d = cnpj.replace(/\D/g, '');
    if (d.length !== 14) return cnpj;
    return `${d.slice(0, 2)}.${d.slice(2, 5)}.${d.slice(5, 8)}/${d.slice(8, 12)}-${d.slice(12)}`;
  }

  confirmarExclusao(cliente: ClienteDto): void {
    this.confirmationService.confirm({
      header: 'Excluir cliente',
      message: `Deseja excluir a empresa "${cliente.nome}"?`,
      icon: 'pi pi-exclamation-triangle',
      acceptLabel: 'Excluir',
      rejectLabel: 'Cancelar',
      acceptButtonStyleClass: 'p-button-danger',
      accept: () => this.excluirCliente(cliente)
    });
  }

  private excluirCliente(cliente: ClienteDto): void {
    this.clienteService.excluir(cliente.id).subscribe({
      next: () => {
        this.clientes.update((lista) => lista.filter((c) => c.id !== cliente.id));
        this.messageService.add({
          severity: 'success',
          summary: 'Sucesso',
          detail: `Cliente "${cliente.nome}" excluído com sucesso.`
        });
      },
      error: (err) => {
        this.messageService.add({
          severity: 'error',
          summary: 'Não foi possível excluir',
          detail: err?.error?.message ?? 'Não foi possível excluir o cliente.',
          life: 6000
        });
      }
    });
  }
}
