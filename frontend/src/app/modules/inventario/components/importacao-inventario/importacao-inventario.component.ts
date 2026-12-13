import { CommonModule } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { ButtonModule } from 'primeng/button';
import { CardModule } from 'primeng/card';
import { DialogModule } from 'primeng/dialog';
import { FileSelectEvent, FileUploadModule } from 'primeng/fileupload';
import { InputTextModule } from 'primeng/inputtext';
import { InputTextareaModule } from 'primeng/inputtextarea';
import { MessageModule } from 'primeng/message';
import { MultiSelectModule } from 'primeng/multiselect';
import { TableModule } from 'primeng/table';
import { TagModule } from 'primeng/tag';
import { ContagemEtapaResumoDto } from '../../../contagem/models/contagem.models';
import { ContagemService } from '../../../contagem/services/contagem.service';
import { UsuarioEmpresaDto } from '../../../empresa/models/empresa.models';
import { EmpresaService } from '../../../empresa/services/empresa.service';
import {
  DivergenciaItemDto,
  ImportacaoPreviewDto,
  InventarioDetalheDto
} from '../../models/inventario.models';
import { InventarioService } from '../../services/inventario.service';

@Component({
  selector: 'app-importacao-inventario',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    RouterLink,
    CardModule,
    ButtonModule,
    DialogModule,
    InputTextModule,
    InputTextareaModule,
    MultiSelectModule,
    TagModule,
    TableModule,
    FileUploadModule,
    MessageModule
  ],
  templateUrl: './importacao-inventario.component.html',
  styleUrl: './importacao-inventario.component.scss'
})
export class ImportacaoInventarioComponent implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly inventarioService = inject(InventarioService);
  private readonly contagemService = inject(ContagemService);
  private readonly empresaService = inject(EmpresaService);

  readonly detalhe = signal<InventarioDetalheDto | null>(null);
  readonly preview = signal<ImportacaoPreviewDto | null>(null);
  readonly etapasContagem = signal<ContagemEtapaResumoDto[]>([]);
  readonly operadores = signal<UsuarioEmpresaDto[]>([]);
  readonly divergencias = signal<DivergenciaItemDto[]>([]);
  readonly itemExcecaoSelecionado = signal<DivergenciaItemDto | null>(null);

  readonly confirmando = signal(false);
  readonly publicando = signal(false);
  readonly atribuindo = signal(false);
  readonly finalizando = signal(false);
  readonly resolvendoExcecao = signal(false);
  readonly encerrando = signal(false);
  readonly exportando = signal(false);
  readonly erro = signal<string | null>(null);
  readonly mensagemSucesso = signal<string | null>(null);

  readonly podeEncerrar = computed(() => {
    const det = this.detalhe();
    if (!det || det.resumo.status === 'RASCUNHO' || det.resumo.status === 'ENCERRADO') {
      return false;
    }
    return det.itens.length > 0 && det.itens.every((i) => i.status === 'VALIDADO');
  });

  operadoresSelecionadosIds: string[] = [];
  modalExcecaoVisivel = false;
  quantidadeExcecao: number | null = 0;
  justificativaExcecao = '';

  private inventarioId = '';
  private arquivoSelecionado: File | null = null;

  ngOnInit(): void {
    this.inventarioId = this.route.snapshot.paramMap.get('id') ?? '';
    this.carregarDetalhe();
  }

  carregarDetalhe(): void {
    if (!this.inventarioId) return;
    this.inventarioService.detalhar(this.inventarioId).subscribe({
      next: (det) => {
        this.detalhe.set(det);
        if (det.resumo.status !== 'RASCUNHO') {
          this.carregarOperacao(det.resumo.empresaId);
        }
      },
      error: () => this.erro.set('Não foi possível carregar os detalhes do inventário.')
    });
  }

  carregarOperacao(empresaId: string): void {
    this.contagemService.listarPorInventario(this.inventarioId).subscribe({
      next: (etapas) => this.etapasContagem.set(etapas)
    });
    this.empresaService.listarUsuarios(empresaId).subscribe({
      next: (usuarios) => this.operadores.set(usuarios)
    });
    this.inventarioService.listarDivergencias(this.inventarioId).subscribe({
      next: (lista) => this.divergencias.set(lista)
    });
  }

  aoSelecionarArquivo(event: FileSelectEvent): void {
    const file = event.files?.[0];
    if (!file) return;
    this.arquivoSelecionado = file;
    this.erro.set(null);
    this.mensagemSucesso.set(null);

    this.inventarioService.previewImportacao(this.inventarioId, file).subscribe({
      next: (prev) => this.preview.set(prev),
      error: (err) => this.erro.set(err?.error?.message ?? 'Erro ao ler a planilha.')
    });
  }

  confirmar(): void {
    if (!this.arquivoSelecionado) return;
    this.confirmando.set(true);
    this.erro.set(null);

    this.inventarioService.confirmarImportacao(this.inventarioId, this.arquivoSelecionado).subscribe({
      next: (res) => {
        this.confirmando.set(false);
        this.preview.set(null);
        this.arquivoSelecionado = null;
        this.mensagemSucesso.set(`${res.totalItensImportados} itens importados com sucesso.`);
        this.carregarDetalhe();
      },
      error: (err) => {
        this.confirmando.set(false);
        this.erro.set(err?.error?.message ?? 'Erro ao confirmar importação.');
      }
    });
  }

  publicar(): void {
    this.publicando.set(true);
    this.erro.set(null);

    this.inventarioService.publicar(this.inventarioId).subscribe({
      next: () => {
        this.publicando.set(false);
        this.mensagemSucesso.set('Inventário publicado! Etapa 1 criada para distribuição aos operadores.');
        this.carregarDetalhe();
      },
      error: (err) => {
        this.publicando.set(false);
        this.erro.set(err?.error?.message ?? 'Erro ao publicar inventário.');
      }
    });
  }

  atribuirEtapa(contagemId: string): void {
    if (this.operadoresSelecionadosIds.length === 0) return;
    this.atribuindo.set(true);
    this.erro.set(null);

    this.contagemService.atribuirEmLote(contagemId, this.operadoresSelecionadosIds).subscribe({
      next: (res) => {
        this.atribuindo.set(false);
        const total = res.reduce((acc, item) => acc + item.totalItensAtribuidos, 0);
        this.mensagemSucesso.set(`${total} itens distribuídos entre ${res.length} usuário(s) com sucesso.`);
        this.operadoresSelecionadosIds = [];
        const empresaId = this.detalhe()?.resumo.empresaId;
        if (empresaId) this.carregarOperacao(empresaId);
      },
      error: (err) => {
        this.atribuindo.set(false);
        this.erro.set(err?.error?.message ?? 'Erro ao distribuir contagem.');
      }
    });
  }

  finalizarEtapa(contagemId: string): void {
    this.finalizando.set(true);
    this.erro.set(null);

    this.contagemService.finalizar(contagemId).subscribe({
      next: (res) => {
        this.finalizando.set(false);
        this.mensagemSucesso.set(
          `${res.etapaFinalizada}ª etapa finalizada: ${res.itensValidados} validado(s), ` +
          `${res.itensEnviadosRecontagem} enviado(s) para recontagem, ` +
          `${res.itensAnaliseSupervisor} para análise do supervisor.`
        );
        this.carregarDetalhe();
      },
      error: (err) => {
        this.finalizando.set(false);
        this.erro.set(err?.error?.message ?? 'Erro ao finalizar etapa.');
      }
    });
  }

  abrirModalExcecao(item: DivergenciaItemDto): void {
    this.itemExcecaoSelecionado.set(item);
    this.quantidadeExcecao = item.contagem3 ?? item.contagem2 ?? item.contagem1 ?? 0;
    this.justificativaExcecao = '';
    this.modalExcecaoVisivel = true;
  }

  confirmarResolucaoExcecao(): void {
    const item = this.itemExcecaoSelecionado();
    if (!item || this.quantidadeExcecao === null || !this.justificativaExcecao.trim()) return;

    this.resolvendoExcecao.set(true);
    this.erro.set(null);

    this.inventarioService
      .resolverExcecao(this.inventarioId, item.itemId, {
        quantidadeValidada: this.quantidadeExcecao,
        justificativa: this.justificativaExcecao.trim()
      })
      .subscribe({
        next: () => {
          this.resolvendoExcecao.set(false);
          this.modalExcecaoVisivel = false;
          this.mensagemSucesso.set(`Exceção do item "${item.descricao}" aprovada e auditada.`);
          this.carregarDetalhe();
        },
        error: (err) => {
          this.resolvendoExcecao.set(false);
          this.erro.set(err?.error?.message ?? 'Erro ao resolver exceção.');
        }
      });
  }

  encerrar(): void {
    this.encerrando.set(true);
    this.erro.set(null);

    this.inventarioService.encerrar(this.inventarioId).subscribe({
      next: () => {
        this.encerrando.set(false);
        this.mensagemSucesso.set('Inventário encerrado com sucesso! Todos os itens estão validados.');
        this.carregarDetalhe();
      },
      error: (err) => {
        this.encerrando.set(false);
        this.erro.set(err?.error?.message ?? 'Erro ao encerrar inventário.');
      }
    });
  }

  exportarExcel(): void {
    this.exportando.set(true);
    this.erro.set(null);

    this.inventarioService.exportarRelatorioXlsx(this.inventarioId).subscribe({
      next: (blob) => {
        this.exportando.set(false);
        const url = URL.createObjectURL(blob);
        const link = document.createElement('a');
        link.href = url;
        link.download = `resultado-inventario-${this.inventarioId.slice(0, 8)}.xlsx`;
        link.click();
        URL.revokeObjectURL(url);
      },
      error: () => {
        this.exportando.set(false);
        this.erro.set('Erro ao exportar relatório Excel.');
      }
    });
  }

  severidadeItem(status: string): 'success' | 'warning' | 'danger' | 'info' {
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
