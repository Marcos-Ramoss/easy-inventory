import { CommonModule } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { ButtonModule } from 'primeng/button';
import { CardModule } from 'primeng/card';
import { DialogModule } from 'primeng/dialog';
import { DropdownModule } from 'primeng/dropdown';
import { InputTextModule } from 'primeng/inputtext';
import { MessageModule } from 'primeng/message';
import { PasswordModule } from 'primeng/password';
import { TableModule } from 'primeng/table';
import { TagModule } from 'primeng/tag';
import { AuthService } from '../../../auth/services/auth.service';
import { EmpresaDto, UsuarioEmpresaDto } from '../../models/empresa.models';
import { EmpresaService } from '../../services/empresa.service';

@Component({
  selector: 'app-usuarios-empresa',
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
    PasswordModule,
    MessageModule,
    TagModule
  ],
  templateUrl: './usuarios-empresa.component.html',
  styleUrl: './usuarios-empresa.component.scss'
})
export class UsuariosEmpresaComponent implements OnInit {
  private readonly empresaService = inject(EmpresaService);
  private readonly authService = inject(AuthService);
  private readonly fb = inject(FormBuilder);

  readonly empresas = signal<EmpresaDto[]>([]);
  readonly usuarios = signal<UsuarioEmpresaDto[]>([]);
  readonly carregando = signal(false);
  readonly salvando = signal(false);
  readonly erro = signal<string | null>(null);
  readonly mensagemSucesso = signal<string | null>(null);

  readonly podeCriar = computed(() => this.authService.usuario()?.perfil === 'ADMIN');

  readonly perfisDisponiveis = [
    { label: 'Operador (Contagem cega)', value: 'OPERADOR' as const },
    { label: 'Supervisor', value: 'SUPERVISOR' as const },
    { label: 'Administrador', value: 'ADMIN' as const }
  ];

  empresaSelecionadaId: string | null = null;
  modalVisivel = false;

  readonly form = this.fb.nonNullable.group({
    nome: ['', [Validators.required, Validators.maxLength(120)]],
    email: ['', [Validators.required, Validators.email]],
    senha: ['', [Validators.required, Validators.minLength(6)]],
    perfil: ['OPERADOR' as 'ADMIN' | 'SUPERVISOR' | 'OPERADOR', Validators.required]
  });

  ngOnInit(): void {
    this.empresaService.listarMinhas().subscribe({
      next: (lista) => {
        this.empresas.set(lista);
        if (lista.length > 0) {
          this.empresaSelecionadaId = lista[0].id;
          this.carregarUsuarios(lista[0].id);
        }
      },
      error: () => this.erro.set('Não foi possível carregar as empresas.')
    });
  }

  carregarUsuarios(empresaId: string): void {
    this.carregando.set(true);
    this.erro.set(null);

    this.empresaService.listarUsuarios(empresaId).subscribe({
      next: (lista) => {
        this.usuarios.set(lista);
        this.carregando.set(false);
      },
      error: () => {
        this.carregando.set(false);
        this.erro.set('Erro ao listar usuários da empresa.');
      }
    });
  }

  abrirModalNovo(): void {
    this.form.reset({ nome: '', email: '', senha: '', perfil: 'OPERADOR' });
    this.mensagemSucesso.set(null);
    this.erro.set(null);
    this.modalVisivel = true;
  }

  criarUsuario(): void {
    if (this.form.invalid || !this.empresaSelecionadaId) return;

    this.salvando.set(true);
    this.erro.set(null);

    this.empresaService.criarUsuario(this.empresaSelecionadaId, this.form.getRawValue()).subscribe({
      next: (criado) => {
        this.salvando.set(false);
        this.modalVisivel = false;
        this.mensagemSucesso.set(`Usuário "${criado.nome}" (${criado.perfil}) cadastrado com sucesso.`);
        this.carregarUsuarios(this.empresaSelecionadaId!);
      },
      error: (err) => {
        this.salvando.set(false);
        this.erro.set(err?.error?.message ?? 'Não foi possível cadastrar o usuário.');
      }
    });
  }

  severidadePerfil(perfil: string): 'info' | 'warning' | 'success' {
    switch (perfil) {
      case 'ADMIN':
        return 'warning';
      case 'SUPERVISOR':
        return 'info';
      default:
        return 'success';
    }
  }
}
