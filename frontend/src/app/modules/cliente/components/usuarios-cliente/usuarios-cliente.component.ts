import { CommonModule } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { MessageService } from 'primeng/api';
import { ButtonModule } from 'primeng/button';
import { CardModule } from 'primeng/card';
import { DialogModule } from 'primeng/dialog';
import { DropdownModule } from 'primeng/dropdown';
import { InputTextModule } from 'primeng/inputtext';
import { PaginatorModule, PaginatorState } from 'primeng/paginator';
import { PasswordModule } from 'primeng/password';
import { TableLazyLoadEvent, TableModule } from 'primeng/table';
import { TagModule } from 'primeng/tag';
import { EmptyStateComponent } from '../../../../shared/components/empty-state/empty-state.component';
import { AuthService } from '../../../auth/services/auth.service';
import { ClienteDto, UsuarioClienteDto } from '../../models/cliente.models';
import { ClienteService } from '../../services/cliente.service';

@Component({
  selector: 'app-usuarios-cliente',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    ReactiveFormsModule,
    CardModule,
    TableModule,
    ButtonModule,
    DropdownModule,
    DialogModule,
    InputTextModule,
    PaginatorModule,
    PasswordModule,
    TagModule,
    EmptyStateComponent
  ],
  templateUrl: './usuarios-cliente.component.html',
  styleUrl: './usuarios-cliente.component.scss'
})
export class UsuariosClienteComponent implements OnInit {
  private readonly clienteService = inject(ClienteService);
  private readonly authService = inject(AuthService);
  private readonly fb = inject(FormBuilder);
  private readonly messageService = inject(MessageService);

  readonly clientes = signal<ClienteDto[]>([]);
  readonly usuarios = signal<UsuarioClienteDto[]>([]);
  readonly carregando = signal(false);
  readonly salvando = signal(false);
  readonly totalElementos = signal(0);
  readonly page = signal(0);
  readonly rows = signal(10);

  readonly podeCriar = computed(() => {
    const perfil = this.authService.usuario()?.perfil;
    return perfil === 'ADMIN' || perfil === 'GERENTE';
  });

  readonly perfisDisponiveis = [
    { label: 'Operador (Contagem cega)', value: 'OPERADOR' as const },
    { label: 'Gerente', value: 'GERENTE' as const },
    { label: 'Administrador', value: 'ADMIN' as const }
  ];

  readonly statusOpcoes = [
    { label: 'Ativo', value: 'ATIVO' as const },
    { label: 'Inativo', value: 'INATIVO' as const }
  ];

  clienteSelecionadoId: string | null = null;
  buscaFiltro = '';
  statusFiltro: 'ATIVO' | 'INATIVO' | null = null;
  modalVisivel = false;
  usuarioEmEdicaoId: string | null = null;

  readonly form = this.fb.nonNullable.group({
    nome: ['', [Validators.required, Validators.maxLength(120)]],
    cpf: [''],
    email: ['', [Validators.required, Validators.email]],
    senha: ['', [Validators.required, Validators.minLength(6)]],
    perfil: ['OPERADOR' as 'ADMIN' | 'GERENTE' | 'OPERADOR', Validators.required],
    status: ['ATIVO' as 'ATIVO' | 'INATIVO', Validators.required]
  });

  ngOnInit(): void {
    this.clienteService.listar().subscribe({
      next: (lista) => {
        this.clientes.set(lista);
        if (lista.length > 0) {
          this.clienteSelecionadoId = lista[0].id;
          this.carregarUsuarios(lista[0].id);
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

  carregarUsuarios(clienteId: string): void {
    this.carregando.set(true);

    this.clienteService
      .listarUsuariosPaginado(clienteId, this.buscaFiltro, this.statusFiltro, this.page(), this.rows())
      .subscribe({
        next: (res) => {
          this.usuarios.set(res.itens);
          this.totalElementos.set(res.totalElementos);
          this.carregando.set(false);
        },
        error: () => {
          this.carregando.set(false);
          this.messageService.add({
            severity: 'error',
            summary: 'Erro',
            detail: 'Erro ao listar usuários do cliente.'
          });
        }
      });
  }

  pesquisarUsuarios(): void {
    if (this.clienteSelecionadoId) {
      this.page.set(0);
      this.carregarUsuarios(this.clienteSelecionadoId);
    }
  }

  limparFiltros(): void {
    this.buscaFiltro = '';
    this.statusFiltro = null;
    if (this.clienteSelecionadoId) {
      this.page.set(0);
      this.carregarUsuarios(this.clienteSelecionadoId);
    }
  }

  aoPaginar(event: TableLazyLoadEvent): void {
    if (!this.clienteSelecionadoId) return;
    const rows = event.rows ?? this.rows();
    const first = event.first ?? 0;
    this.rows.set(rows);
    this.page.set(Math.floor(first / rows));
    this.carregarUsuarios(this.clienteSelecionadoId);
  }

  aoPaginarMobile(event: PaginatorState): void {
    if (!this.clienteSelecionadoId) return;
    this.rows.set(event.rows ?? this.rows());
    this.page.set(event.page ?? 0);
    this.carregarUsuarios(this.clienteSelecionadoId);
  }

  abrirModalNovo(): void {
    this.usuarioEmEdicaoId = null;
    this.form.controls.email.setValidators([Validators.required, Validators.email]);
    this.form.controls.email.enable();
    this.form.controls.senha.setValidators([Validators.required, Validators.minLength(6)]);
    this.form.controls.email.updateValueAndValidity();
    this.form.controls.senha.updateValueAndValidity();
    this.form.reset({ nome: '', cpf: '', email: '', senha: '', perfil: 'OPERADOR', status: 'ATIVO' });
    this.modalVisivel = true;
  }

  abrirModalEditar(usuario: UsuarioClienteDto): void {
    this.usuarioEmEdicaoId = usuario.usuarioId;
    this.form.controls.email.clearValidators();
    this.form.controls.email.disable();
    this.form.controls.senha.setValidators([Validators.minLength(6)]);
    this.form.controls.email.updateValueAndValidity();
    this.form.controls.senha.updateValueAndValidity();
    this.form.reset({
      nome: usuario.nome,
      cpf: usuario.cpf ?? '',
      email: usuario.email,
      senha: '',
      perfil: usuario.perfil as 'ADMIN' | 'GERENTE' | 'OPERADOR',
      status: usuario.status
    });
    this.modalVisivel = true;
  }

  salvarUsuario(): void {
    if (this.form.invalid || !this.clienteSelecionadoId) return;

    this.salvando.set(true);
    const raw = this.form.getRawValue();

    if (this.usuarioEmEdicaoId) {
      this.clienteService
        .atualizarUsuario(this.clienteSelecionadoId, this.usuarioEmEdicaoId, {
          nome: raw.nome,
          cpf: raw.cpf || null,
          perfil: raw.perfil,
          status: raw.status,
          novaSenha: raw.senha?.trim() ? raw.senha : null
        })
        .subscribe({
          next: (atualizado) => {
            this.salvando.set(false);
            this.modalVisivel = false;
            this.messageService.add({
              severity: 'success',
              summary: 'Sucesso',
              detail: `Usuário "${atualizado.nome}" atualizado com sucesso.`
            });
            this.carregarUsuarios(this.clienteSelecionadoId!);
          },
          error: (err) => {
            this.salvando.set(false);
            this.messageService.add({
              severity: 'error',
              summary: 'Erro',
              detail: err?.error?.message ?? 'Não foi possível atualizar o usuário.'
            });
          }
        });
      return;
    }

    this.clienteService
      .criarUsuario(this.clienteSelecionadoId, {
        nome: raw.nome,
        cpf: raw.cpf || null,
        email: raw.email,
        senha: raw.senha,
        perfil: raw.perfil
      })
      .subscribe({
        next: (criado) => {
          this.salvando.set(false);
          this.modalVisivel = false;
          this.messageService.add({
            severity: 'success',
            summary: 'Sucesso',
            detail: `Usuário "${criado.nome}" (${criado.perfil}) cadastrado com sucesso.`
          });
          this.carregarUsuarios(this.clienteSelecionadoId!);
        },
        error: (err) => {
          this.salvando.set(false);
          this.messageService.add({
            severity: 'error',
            summary: 'Erro',
            detail: err?.error?.message ?? 'Não foi possível cadastrar o usuário.'
          });
        }
      });
  }

  alternarStatus(usuario: UsuarioClienteDto): void {
    if (!this.clienteSelecionadoId) return;
    const novoStatus = usuario.status === 'ATIVO' ? 'INATIVO' : 'ATIVO';

    this.clienteService
      .atualizarUsuario(this.clienteSelecionadoId, usuario.usuarioId, {
        nome: usuario.nome,
        cpf: usuario.cpf,
        perfil: usuario.perfil as 'ADMIN' | 'GERENTE' | 'OPERADOR',
        status: novoStatus
      })
      .subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Sucesso',
            detail: `Usuário ${novoStatus === 'ATIVO' ? 'ativado' : 'inativado'} com sucesso.`
          });
          this.carregarUsuarios(this.clienteSelecionadoId!);
        },
        error: (err) => {
          this.messageService.add({
            severity: 'error',
            summary: 'Erro',
            detail: err?.error?.message ?? 'Não foi possível alterar o status do usuário.'
          });
        }
      });
  }

  severidadePerfil(perfil: string): 'info' | 'warning' | 'success' {
    switch (perfil) {
      case 'ADMIN':
        return 'warning';
      case 'GERENTE':
        return 'info';
      default:
        return 'success';
    }
  }
}
