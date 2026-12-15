import { CommonModule } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { MessageService } from 'primeng/api';
import { ButtonModule } from 'primeng/button';
import { CardModule } from 'primeng/card';
import { DialogModule } from 'primeng/dialog';
import { DropdownModule } from 'primeng/dropdown';
import { InputTextModule } from 'primeng/inputtext';
import { PasswordModule } from 'primeng/password';
import { TableModule } from 'primeng/table';
import { TagModule } from 'primeng/tag';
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
    PasswordModule,
    TagModule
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

  readonly podeCriar = computed(() => {
    const perfil = this.authService.usuario()?.perfil;
    return perfil === 'ADMIN' || perfil === 'GERENTE';
  });

  readonly perfisDisponiveis = [
    { label: 'Operador (Contagem cega)', value: 'OPERADOR' as const },
    { label: 'Gerente', value: 'GERENTE' as const },
    { label: 'Administrador', value: 'ADMIN' as const }
  ];

  clienteSelecionadoId: string | null = null;
  modalVisivel = false;

  readonly form = this.fb.nonNullable.group({
    nome: ['', [Validators.required, Validators.maxLength(120)]],
    cpf: [''],
    email: ['', [Validators.required, Validators.email]],
    senha: ['', [Validators.required, Validators.minLength(6)]],
    perfil: ['OPERADOR' as 'ADMIN' | 'GERENTE' | 'OPERADOR', Validators.required]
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

    this.clienteService.listarUsuarios(clienteId).subscribe({
      next: (lista) => {
        this.usuarios.set(lista);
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

  abrirModalNovo(): void {
    this.form.reset({ nome: '', cpf: '', email: '', senha: '', perfil: 'OPERADOR' });
    this.modalVisivel = true;
  }

  criarUsuario(): void {
    if (this.form.invalid || !this.clienteSelecionadoId) return;

    this.salvando.set(true);

    this.clienteService.criarUsuario(this.clienteSelecionadoId, this.form.getRawValue()).subscribe({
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
