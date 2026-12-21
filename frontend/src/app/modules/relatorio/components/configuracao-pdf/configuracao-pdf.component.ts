import { CommonModule } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { MessageService } from 'primeng/api';
import { ButtonModule } from 'primeng/button';
import { CardModule } from 'primeng/card';
import { CheckboxModule } from 'primeng/checkbox';
import { DropdownModule } from 'primeng/dropdown';
import { InputTextModule } from 'primeng/inputtext';
import { SkeletonModule } from 'primeng/skeleton';
import { ClienteDto } from '../../../cliente/models/cliente.models';
import { ClienteService } from '../../../cliente/services/cliente.service';
import { RelatorioService } from '../../services/relatorio.service';

@Component({
  selector: 'app-configuracao-pdf',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    ReactiveFormsModule,
    CardModule,
    ButtonModule,
    DropdownModule,
    InputTextModule,
    CheckboxModule,
    SkeletonModule
  ],
  templateUrl: './configuracao-pdf.component.html',
  styleUrl: './configuracao-pdf.component.scss'
})
export class ConfiguracaoPdfComponent implements OnInit {
  private readonly clienteService = inject(ClienteService);
  private readonly relatorioService = inject(RelatorioService);
  private readonly fb = inject(FormBuilder);
  private readonly messageService = inject(MessageService);

  readonly clientes = signal<ClienteDto[]>([]);
  readonly carregando = signal(false);
  readonly salvando = signal(false);
  readonly logoBase64 = signal<string | null>(null);

  readonly coresSugeridas = [
    { nome: 'Azul Marinho', hex: '#1E3A8A' },
    { nome: 'Azul Elétrico', hex: '#2563EB' },
    { nome: 'Verde Esmeralda', hex: '#0F766E' },
    { nome: 'Slate Escuro', hex: '#0F172A' },
    { nome: 'Vinho Corporativo', hex: '#991B1B' }
  ];

  clienteSelecionadoId: string | null = null;

  readonly clienteAtualNome = computed(() => {
    const cli = this.clientes().find((c) => c.id === this.clienteSelecionadoId);
    return cli?.nome ?? 'Empresa Exemplo';
  });

  readonly form = this.fb.nonNullable.group({
    corPrimaria: ['#1E3A8A', [Validators.required, Validators.pattern(/^#[0-9A-Fa-f]{6}$/)]],
    tituloRelatorio: ['Relatório de Inventário Físico', [Validators.required, Validators.maxLength(120)]],
    subtituloRelatorio: ['', Validators.maxLength(180)],
    textoRodape: ['', Validators.maxLength(180)],
    assinatura1Label: ['Gerente Responsável', [Validators.required, Validators.maxLength(80)]],
    assinatura2Label: ['Auditor / Conferente', [Validators.required, Validators.maxLength(80)]],
    exibirDivergencias: [true]
  });

  ngOnInit(): void {
    this.clienteService.listar().subscribe({
      next: (lista) => {
        this.clientes.set(lista);
        if (lista.length > 0) {
          this.clienteSelecionadoId = lista[0].id;
          this.carregarConfiguracao(lista[0].id);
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

  carregarConfiguracao(clienteId: string): void {
    this.carregando.set(true);
    this.relatorioService.obterConfiguracaoPdf(clienteId).subscribe({
      next: (cfg) => {
        this.carregando.set(false);
        this.logoBase64.set(cfg.logoBase64 ?? null);
        this.form.reset({
          corPrimaria: cfg.corPrimaria || '#1E3A8A',
          tituloRelatorio: cfg.tituloRelatorio || 'Relatório de Inventário Físico',
          subtituloRelatorio: cfg.subtituloRelatorio ?? '',
          textoRodape: cfg.textoRodape ?? '',
          assinatura1Label: cfg.assinatura1Label || 'Gerente Responsável',
          assinatura2Label: cfg.assinatura2Label || 'Auditor / Conferente',
          exibirDivergencias: cfg.exibirDivergencias
        });
      },
      error: () => {
        this.carregando.set(false);
        this.messageService.add({
          severity: 'error',
          summary: 'Erro',
          detail: 'Erro ao carregar configuração do PDF.'
        });
      }
    });
  }

  selecionarCor(hex: string): void {
    this.form.controls.corPrimaria.setValue(hex);
  }

  aoSelecionarLogo(event: Event): void {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0];
    if (!file) return;

    if (file.type !== 'image/png' && file.type !== 'image/jpeg') {
      this.messageService.add({
        severity: 'warn',
        summary: 'Formato inválido',
        detail: 'Envie uma imagem PNG ou JPG.'
      });
      return;
    }

    if (file.size > 1_000_000) {
      this.messageService.add({
        severity: 'warn',
        summary: 'Arquivo grande',
        detail: 'A logo deve ter no máximo 1 MB.'
      });
      return;
    }

    const reader = new FileReader();
    reader.onload = () => {
      this.logoBase64.set(reader.result as string);
    };
    reader.readAsDataURL(file);
    input.value = '';
  }

  removerLogo(): void {
    this.logoBase64.set(null);
  }

  salvar(): void {
    if (this.form.invalid || !this.clienteSelecionadoId) return;

    this.salvando.set(true);
    const val = this.form.getRawValue();

    this.relatorioService
      .salvarConfiguracaoPdf(this.clienteSelecionadoId, {
        corPrimaria: val.corPrimaria,
        tituloRelatorio: val.tituloRelatorio,
        subtituloRelatorio: val.subtituloRelatorio || null,
        textoRodape: val.textoRodape || null,
        assinatura1Label: val.assinatura1Label,
        assinatura2Label: val.assinatura2Label,
        exibirDivergencias: val.exibirDivergencias,
        logoBase64: this.logoBase64()
      })
      .subscribe({
        next: () => {
          this.salvando.set(false);
          this.messageService.add({
            severity: 'success',
            summary: 'Sucesso',
            detail: 'Tema do relatório PDF salvo com sucesso!'
          });
        },
        error: (err) => {
          this.salvando.set(false);
          this.messageService.add({
            severity: 'error',
            summary: 'Erro',
            detail: err?.error?.message ?? 'Erro ao salvar configuração do PDF.'
          });
        }
      });
  }
}
