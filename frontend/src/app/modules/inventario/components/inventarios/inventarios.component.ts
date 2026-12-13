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
import { EmpresaDto, EstoqueDto } from '../../../empresa/models/empresa.models';
import { EmpresaService } from '../../../empresa/services/empresa.service';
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
    TagModule,
    DropdownModule,
    DialogModule,
    InputTextModule,
    MessageModule
  ],
  templateUrl: './inventarios.component.html',
  styleUrl: './inventarios.component.scss'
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
