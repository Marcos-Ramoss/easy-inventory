import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { ButtonModule } from 'primeng/button';
import { CardModule } from 'primeng/card';
import { DialogModule } from 'primeng/dialog';
import { DropdownModule } from 'primeng/dropdown';
import { InputTextModule } from 'primeng/inputtext';
import { MessageModule } from 'primeng/message';
import { TableModule } from 'primeng/table';
import { TagModule } from 'primeng/tag';
import { EmpresaDto, EmpresaService, EstoqueDto } from '../../core/services/empresa.service';
import { InventarioDto, InventarioService } from '../../core/services/inventario.service';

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
    TagModule,
    DropdownModule,
    DialogModule,
    InputTextModule,
    MessageModule
  ],
  template: `
    <div class="flex flex-column gap-4">
      <div class="flex justify-content-between align-items-center flex-wrap gap-3">
        <div>
          <h2 class="m-0 text-2xl font-bold text-900">Inventários</h2>
          <span class="text-sm text-600">Crie, importe a planilha Excel e publique para contagem</span>
        </div>

        <div class="flex align-items-center gap-2 flex-wrap">
          <p-dropdown
            [options]="empresas()"
            [(ngModel)]="empresaSelecionadaId"
            optionLabel="nome"
            optionValue="id"
            placeholder="Selecione a empresa"
            (onChange)="aoSelecionarEmpresa($event.value)" />
          <p-button
            label="Novo inventário"
            icon="pi pi-plus"
            [disabled]="!empresaSelecionadaId"
            (onClick)="abrirModalNovo()" />
        </div>
      </div>

      @if (erro()) {
        <p-message severity="error" [text]="erro()!" styleClass="w-full" />
      }

      <p-card>
        <p-table
          [value]="inventarios()"
          [loading]="carregando()"
          [tableStyle]="{ 'min-width': '44rem' }"
          styleClass="p-datatable-sm">
          <ng-template pTemplate="header">
            <tr>
              <th>Descrição</th>
              <th>Data Ref.</th>
              <th>Itens</th>
              <th>Status</th>
              <th style="width: 12rem;">Ações</th>
            </tr>
          </ng-template>
          <ng-template pTemplate="body" let-inv>
            <tr>
              <td class="font-medium">{{ inv.descricao }}</td>
              <td>{{ inv.dataReferencia | date:'dd/MM/yyyy' }}</td>
              <td>{{ inv.totalItens }}</td>
              <td>
                <p-tag [value]="inv.status" [severity]="severidadeStatus(inv.status)" />
              </td>
              <td>
                <div class="flex gap-2">
                  <p-button
                    label="Importar / Abrir"
                    icon="pi pi-folder-open"
                    size="small"
                    [outlined]="true"
                    (onClick)="abrirDetalhe(inv.id)" />
                </div>
              </td>
            </tr>
          </ng-template>
          <ng-template pTemplate="emptymessage">
            <tr>
              <td colspan="5" class="text-center text-600 py-4">
                Nenhum inventário encontrado para esta empresa.
              </td>
            </tr>
          </ng-template>
        </p-table>
      </p-card>
    </div>

    <p-dialog
      header="Novo Inventário"
      [(visible)]="modalVisivel"
      [modal]="true"
      [style]="{ width: '460px', maxWidth: '95vw' }">
      <form [formGroup]="form" (ngSubmit)="criarInventario()" class="flex flex-column gap-3 pt-2">
        <div class="flex flex-column gap-2">
          <label class="font-medium text-sm">Estoque / Depósito</label>
          <p-dropdown
            [options]="estoques()"
            formControlName="estoqueId"
            optionLabel="nome"
            optionValue="id"
            placeholder="Selecione o estoque"
            styleClass="w-full" />
        </div>

        <div class="flex flex-column gap-2">
          <label for="descricao" class="font-medium text-sm">Descrição</label>
          <input
            id="descricao"
            type="text"
            pInputText
            formControlName="descricao"
            placeholder="Ex: Inventário Geral Dezembro"
            class="w-full" />
        </div>

        <div class="flex flex-column gap-2">
          <label for="dataReferencia" class="font-medium text-sm">Data de referência</label>
          <input
            id="dataReferencia"
            type="date"
            pInputText
            formControlName="dataReferencia"
            class="w-full" />
        </div>

        <div class="flex justify-content-end gap-2 mt-2">
          <p-button label="Cancelar" [text]="true" severity="secondary" (onClick)="modalVisivel = false" />
          <p-button type="submit" label="Criar rascunho" icon="pi pi-check" [loading]="salvando()" [disabled]="form.invalid || salvando()" />
        </div>
      </form>
    </p-dialog>
  `
})
export class InventariosComponent implements OnInit {
  private readonly empresaService = inject(EmpresaService);
  private readonly inventarioService = inject(InventarioService);
  private readonly fb = inject(FormBuilder);
  private readonly router = inject(Router);

  readonly empresas = signal<EmpresaDto[]>([]);
  readonly estoques = signal<EstoqueDto[]>([]);
  readonly inventarios = signal<InventarioDto[]>([]);
  readonly carregando = signal(false);
  readonly salvando = signal(false);
  readonly erro = signal<string | null>(null);

  empresaSelecionadaId: string | null = null;
  modalVisivel = false;

  readonly form = this.fb.nonNullable.group({
    estoqueId: ['', Validators.required],
    descricao: ['', Validators.required],
    dataReferencia: [new Date().toISOString().slice(0, 10), Validators.required]
  });

  ngOnInit(): void {
    this.empresaService.listarMinhas().subscribe({
      next: (lista) => {
        this.empresas.set(lista);
        if (lista.length > 0) {
          this.empresaSelecionadaId = lista[0].id;
          this.aoSelecionarEmpresa(lista[0].id);
        }
      },
      error: () => this.erro.set('Não foi possível carregar as empresas vinculadas.')
    });
  }

  aoSelecionarEmpresa(empresaId: string): void {
    this.carregando.set(true);
    this.erro.set(null);

    this.empresaService.listarEstoques(empresaId).subscribe({
      next: (lista) => this.estoques.set(lista)
    });

    this.inventarioService.listar(empresaId).subscribe({
      next: (lista) => {
        this.inventarios.set(lista);
        this.carregando.set(false);
      },
      error: () => {
        this.carregando.set(false);
        this.erro.set('Erro ao listar inventários.');
      }
    });
  }

  abrirModalNovo(): void {
    this.form.reset({
      estoqueId: this.estoques()[0]?.id ?? '',
      descricao: '',
      dataReferencia: new Date().toISOString().slice(0, 10)
    });
    this.modalVisivel = true;
  }

  criarInventario(): void {
    if (this.form.invalid || !this.empresaSelecionadaId) return;

    this.salvando.set(true);
    const val = this.form.getRawValue();
    this.inventarioService
      .criar({
        empresaId: this.empresaSelecionadaId,
        estoqueId: val.estoqueId,
        descricao: val.descricao,
        dataReferencia: val.dataReferencia
      })
      .subscribe({
        next: (criado) => {
          this.salvando.set(false);
          this.modalVisivel = false;
          this.abrirDetalhe(criado.id);
        },
        error: (err) => {
          this.salvando.set(false);
          this.erro.set(err?.error?.message ?? 'Erro ao criar inventário.');
        }
      });
  }

  abrirDetalhe(id: string): void {
    this.router.navigate(['/inventarios', id]);
  }

  severidadeStatus(status: string): 'info' | 'success' | 'warning' | 'danger' {
    switch (status) {
      case 'PUBLICADO':
      case 'ENCERRADO':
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
