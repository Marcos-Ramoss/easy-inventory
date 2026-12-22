  import { CommonModule } from '@angular/common';
import { Component, DestroyRef, OnInit, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { interval } from 'rxjs';
import { MessageService } from 'primeng/api';
import { ButtonModule } from 'primeng/button';
import { CardModule } from 'primeng/card';
import { DialogModule } from 'primeng/dialog';
import { DropdownModule } from 'primeng/dropdown';
import { FileSelectEvent, FileUpload, FileUploadModule } from 'primeng/fileupload';
import { InputTextModule } from 'primeng/inputtext';
import { InputTextareaModule } from 'primeng/inputtextarea';
import { MultiSelectModule } from 'primeng/multiselect';
import { PaginatorModule, PaginatorState } from 'primeng/paginator';
import { TableLazyLoadEvent, TableModule } from 'primeng/table';
import { TagModule } from 'primeng/tag';
import { EmptyStateComponent } from '../../../../shared/components/empty-state/empty-state.component';
import { UsuarioClienteDto } from '../../../cliente/models/cliente.models';
import { ClienteService } from '../../../cliente/services/cliente.service';
import { ContagemEtapaResumoDto } from '../../../contagem/models/contagem.models';
import { ContagemService } from '../../../contagem/services/contagem.service';
import {
  DivergenciaItemDto,
  HistoricoMovimentoItemDto,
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
    DropdownModule,
    InputTextModule,
    InputTextareaModule,
    MultiSelectModule,
    PaginatorModule,
    TagModule,
    TableModule,
    FileUploadModule,
    EmptyStateComponent
  ],
  templateUrl: './importacao-inventario.component.html',
  styleUrl: './importacao-inventario.component.scss'
})
export class ImportacaoInventarioComponent implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly inventarioService = inject(InventarioService);
  private readonly contagemService = inject(ContagemService);
  private readonly clienteService = inject(ClienteService);
  private readonly messageService = inject(MessageService);
  private readonly destroyRef = inject(DestroyRef);

  readonly detalhe = signal<InventarioDetalheDto | null>(null);
  readonly preview = signal<ImportacaoPreviewDto | null>(null);
  readonly rodadas = signal<ContagemEtapaResumoDto[]>([]);
  readonly operadores = signal<UsuarioClienteDto[]>([]);
  readonly divergencias = signal<DivergenciaItemDto[]>([]);
  readonly itemExcecaoSelecionado = signal<DivergenciaItemDto | null>(null);
  readonly operacoesHistorico = signal<HistoricoMovimentoItemDto[]>([]);
  readonly itemHistoricoSelecionado = signal<DivergenciaItemDto | null>(null);
  readonly carregandoHistorico = signal(false);
  modalHistoricoVisivel = false;

  readonly confirmando = signal(false);
  readonly liberando = signal(false);
  readonly atribuindo = signal(false);
  readonly fechandoRodada = signal(false);
  readonly resolvendoExcecao = signal(false);
  readonly finalizandoInventario = signal(false);
  readonly exportando = signal(false);
  readonly exportandoPdf = signal(false);
  readonly baixandoModelo = signal(false);

  readonly filtroBusca = signal('');
  readonly filtroOperador = signal<string | null>(null);
  readonly somenteDivergencias = signal(false);
  readonly pageReconciliacao = signal(0);
  readonly rowsReconciliacao = signal(15);
  readonly totalElementosReconciliacao = signal(0);
  readonly totalProdutosReconciliacao = signal(0);
  readonly totalSemDivergencia = signal(0);
  readonly totalComDivergencia = signal(0);
  readonly operadoresNomes = signal<string[]>([]);

  readonly operadoresFiltro = computed(() =>
    this.operadoresNomes().map((nome) => ({ label: nome, value: nome }))
  );

  aplicarFiltrosReconciliacao(): void {
    this.pageReconciliacao.set(0);
    this.carregarDivergenciasPaginadas();
  }

  aoPaginarReconciliacao(event: TableLazyLoadEvent): void {
    const rows = event.rows ?? this.rowsReconciliacao();
    const first = event.first ?? 0;
    const page = Math.floor(first / rows);
    this.rowsReconciliacao.set(rows);
    this.pageReconciliacao.set(page);
    this.carregarDivergenciasPaginadas();
  }

  aoPaginarMobile(event: PaginatorState): void {
    const rows = event.rows ?? this.rowsReconciliacao();
    const page = event.page ?? 0;
    this.rowsReconciliacao.set(rows);
    this.pageReconciliacao.set(page);
    this.carregarDivergenciasPaginadas();
  }

  limparFiltrosReconciliacao(): void {
    this.filtroBusca.set('');
    this.filtroOperador.set(null);
    this.somenteDivergencias.set(false);
    this.pageReconciliacao.set(0);
    this.carregarDivergenciasPaginadas();
  }

  readonly podeFinalizar = computed(() => {
    const det = this.detalhe();
    if (!det || det.resumo.status === 'ABERTO' || det.resumo.status === 'FINALIZADO') {
      return false;
    }
    return det.itens.length > 0 && det.itens.every((i) => i.status === 'VALIDADO');
  });

  labelDistribuir(rodada: ContagemEtapaResumoDto): string {
    if (rodada.numeroContagem === 1) {
      return rodada.totalItens === 1 ? 'Distribuir item' : 'Distribuir itens';
    }
    const emRecontagem = this.divergencias().filter((d) => d.status === 'RECONTAGEM');
    if (emRecontagem.length === 1) {
      return `Distribuir recontagem: ${emRecontagem[0].nome}`;
    }
    return `Distribuir recontagem (${rodada.totalItens} itens)`;
  }

  operadoresSelecionadosIds: string[] = [];
  modalExcecaoVisivel = false;
  quantidadeExcecao: number | null = 0;
  justificativaExcecao = '';

  private inventarioId = '';
  private arquivoSelecionado: File | null = null;

  ngOnInit(): void {
    this.inventarioId = this.route.snapshot.paramMap.get('id') ?? '';
    this.carregarDetalhe();
    this.iniciarAtualizacaoAutomatica();
  }

  /**
   * Atualização automática silenciosa (polling RxJS a cada 5 segundos):
   * Quando o operador registra uma quantidade ou clica em "Finalizar Contagem" no celular,
   * esta assinatura atualiza rodadas e divergências em segundo plano sem recarregar a tela
   * (apenas enquanto o inventário estiver EM_CONTAGEM, sendo encerrada ao sair da página).
   */
  private iniciarAtualizacaoAutomatica(): void {
    interval(5000)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(() => {
        if (this.detalhe()?.resumo.status !== 'EM_CONTAGEM') {
          return;
        }
        this.contagemService.listarPorInventario(this.inventarioId).subscribe({
          next: (lista) => this.rodadas.set(lista)
        });
        this.carregarDivergenciasPaginadas();
      });
  }

  carregarDetalhe(): void {
    if (!this.inventarioId) return;
    this.inventarioService.detalhar(this.inventarioId).subscribe({
      next: (det) => {
        this.detalhe.set(det);
        if (det.resumo.status !== 'ABERTO') {
          this.carregarOperacao(det.resumo.clienteId);
        }
      },
      error: () =>
        this.messageService.add({
          severity: 'error',
          summary: 'Erro',
          detail: 'Não foi possível carregar os detalhes do inventário.'
        })
    });
  }

  carregarOperacao(clienteId: string): void {
    this.contagemService.listarPorInventario(this.inventarioId).subscribe({
      next: (lista) => this.rodadas.set(lista)
    });
    this.clienteService.listarUsuarios(clienteId).subscribe({
      next: (usuarios) => this.operadores.set(usuarios)
    });
    this.carregarDivergenciasPaginadas();
  }

  carregarDivergenciasPaginadas(): void {
    if (!this.inventarioId) return;
    this.inventarioService
      .listarDivergenciasPaginado(this.inventarioId, {
        busca: this.filtroBusca(),
        operador: this.filtroOperador(),
        somenteDivergencias: this.somenteDivergencias(),
        page: this.pageReconciliacao(),
        size: this.rowsReconciliacao()
      })
      .subscribe({
        next: (res) => {
          this.divergencias.set(res.itens);
          this.totalElementosReconciliacao.set(res.totalElementos);
          this.totalProdutosReconciliacao.set(res.totalProdutos);
          this.totalSemDivergencia.set(res.totalSemDivergencia);
          this.totalComDivergencia.set(res.totalComDivergencia);
          this.operadoresNomes.set(res.operadores);
        }
      });
  }

  aoSelecionarArquivo(event: FileSelectEvent, fileUpload?: FileUpload): void {
    const file = event.files?.[0];
    if (!file) return;
    this.arquivoSelecionado = file;
    // Limpa o estado interno do p-fileUpload basic para permitir selecionar outro arquivo em seguida
    fileUpload?.clear();

    this.inventarioService.previewImportacao(this.inventarioId, file).subscribe({
      next: (prev) => this.preview.set(prev),
      error: (err) =>
        this.messageService.add({
          severity: 'error',
          summary: 'Erro',
          detail: err?.error?.message ?? 'Erro ao ler a planilha.'
        })
    });
  }

  cancelarPreview(): void {
    this.preview.set(null);
    this.arquivoSelecionado = null;
  }

  confirmar(): void {
    if (!this.arquivoSelecionado) return;
    this.confirmando.set(true);

    this.inventarioService.confirmarImportacao(this.inventarioId, this.arquivoSelecionado).subscribe({
      next: (res) => {
        this.confirmando.set(false);
        this.preview.set(null);
        this.arquivoSelecionado = null;
        this.messageService.add({
          severity: 'success',
          summary: 'Sucesso',
          detail: `${res.totalItensImportados} itens importados com sucesso.`
        });
        this.carregarDetalhe();
      },
      error: (err) => {
        this.confirmando.set(false);
        this.messageService.add({
          severity: 'error',
          summary: 'Erro',
          detail: err?.error?.message ?? 'Erro ao confirmar importação.'
        });
      }
    });
  }

  liberar(): void {
    this.liberando.set(true);

    this.inventarioService.liberarParaContagem(this.inventarioId).subscribe({
      next: () => {
        this.liberando.set(false);
        this.messageService.add({
          severity: 'success',
          summary: 'Sucesso',
          detail: 'Inventário liberado! 1ª Rodada criada para distribuição aos operadores.'
        });
        this.carregarDetalhe();
      },
      error: (err) => {
        this.liberando.set(false);
        this.messageService.add({
          severity: 'error',
          summary: 'Erro',
          detail: err?.error?.message ?? 'Erro ao liberar inventário para contagem.'
        });
      }
    });
  }

  atribuirRodada(rodadaId: string): void {
    if (this.operadoresSelecionadosIds.length === 0) return;
    this.atribuindo.set(true);

    this.contagemService.atribuirEmLote(rodadaId, this.operadoresSelecionadosIds).subscribe({
      next: (res) => {
        this.atribuindo.set(false);
        const total = res.reduce((acc, item) => acc + item.totalItensAtribuidos, 0);
        this.messageService.add({
          severity: 'success',
          summary: 'Sucesso',
          detail: `${total} itens distribuídos entre ${res.length} usuário(s) com sucesso.`
        });
        this.operadoresSelecionadosIds = [];
        const clienteId = this.detalhe()?.resumo.clienteId;
        if (clienteId) this.carregarOperacao(clienteId);
      },
      error: (err) => {
        this.atribuindo.set(false);
        this.messageService.add({
          severity: 'error',
          summary: 'Erro',
          detail: err?.error?.message ?? 'Erro ao distribuir contagem.'
        });
      }
    });
  }

  fecharRodada(rodadaId: string): void {
    this.fechandoRodada.set(true);

    this.contagemService.finalizar(rodadaId).subscribe({
      next: (res) => {
        this.fechandoRodada.set(false);
        this.messageService.add({
          severity: 'success',
          summary: 'Rodada fechada',
          detail:
            `${res.etapaFinalizada}ª rodada fechada: ${res.itensValidados} validado(s), ` +
            `${res.itensEnviadosRecontagem} enviado(s) para recontagem, ` +
            `${res.itensAnaliseSupervisor} para análise do supervisor.`
        });
        this.carregarDetalhe();
      },
      error: (err) => {
        this.fechandoRodada.set(false);
        this.messageService.add({
          severity: 'error',
          summary: 'Erro',
          detail: err?.error?.message ?? 'Erro ao fechar rodada.'
        });
      }
    });
  }

  abrirHistorico(item: DivergenciaItemDto): void {
    this.itemHistoricoSelecionado.set(item);
    this.operacoesHistorico.set([]);
    this.carregandoHistorico.set(true);
    this.modalHistoricoVisivel = true;

    this.inventarioService.listarHistoricoItem(this.inventarioId, item.itemId).subscribe({
      next: (lista) => {
        this.operacoesHistorico.set(lista);
        this.carregandoHistorico.set(false);
      },
      error: () => {
        this.carregandoHistorico.set(false);
        this.messageService.add({
          severity: 'error',
          summary: 'Erro',
          detail: 'Não foi possível carregar o histórico de auditoria do item.'
        });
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

    this.inventarioService
      .resolverExcecao(this.inventarioId, item.itemId, {
        quantidadeValidada: this.quantidadeExcecao,
        justificativa: this.justificativaExcecao.trim()
      })
      .subscribe({
        next: () => {
          this.resolvendoExcecao.set(false);
          this.modalExcecaoVisivel = false;
          this.messageService.add({
            severity: 'success',
            summary: 'Sucesso',
            detail: `Exceção do item "${item.nome}" aprovada e auditada.`
          });
          this.carregarDetalhe();
        },
        error: (err) => {
          this.resolvendoExcecao.set(false);
          this.messageService.add({
            severity: 'error',
            summary: 'Erro',
            detail: err?.error?.message ?? 'Erro ao resolver exceção.'
          });
        }
      });
  }

  finalizarInventario(): void {
    this.finalizandoInventario.set(true);

    this.inventarioService.finalizar(this.inventarioId).subscribe({
      next: () => {
        this.finalizandoInventario.set(false);
        this.messageService.add({
          severity: 'success',
          summary: 'Sucesso',
          detail: 'Inventário finalizado com sucesso! Todos os itens estão validados.'
        });
        this.carregarDetalhe();
      },
      error: (err) => {
        this.finalizandoInventario.set(false);
        this.messageService.add({
          severity: 'error',
          summary: 'Erro',
          detail: err?.error?.message ?? 'Erro ao finalizar inventário.'
        });
      }
    });
  }

  exportarExcel(): void {
    this.exportando.set(true);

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
        this.messageService.add({
          severity: 'error',
          summary: 'Erro',
          detail: 'Erro ao exportar relatório Excel.'
        });
      }
    });
  }

  exportarPdf(): void {
    this.exportandoPdf.set(true);

    this.inventarioService.exportarRelatorioPdf(this.inventarioId).subscribe({
      next: (blob) => {
        this.exportandoPdf.set(false);
        const url = URL.createObjectURL(blob);
        const link = document.createElement('a');
        link.href = url;
        link.download = `relatorio-inventario-${this.inventarioId.slice(0, 8)}.pdf`;
        link.click();
        URL.revokeObjectURL(url);
      },
      error: () => {
        this.exportandoPdf.set(false);
        this.messageService.add({
          severity: 'error',
          summary: 'Erro',
          detail: 'Erro ao exportar relatório PDF.'
        });
      }
    });
  }

  baixarModelo(): void {
    this.baixandoModelo.set(true);

    this.inventarioService.baixarModeloPlanilha().subscribe({
      next: (blob) => {
        this.baixandoModelo.set(false);
        const url = URL.createObjectURL(blob);
        const link = document.createElement('a');
        link.href = url;
        link.download = 'modelo-importacao-easy-inventory.xlsx';
        link.click();
        URL.revokeObjectURL(url);
      },
      error: () => {
        this.baixandoModelo.set(false);
        this.messageService.add({
          severity: 'error',
          summary: 'Erro',
          detail: 'Erro ao baixar planilha modelo.'
        });
      }
    });
  }

  formatarTipoMovimento(tipo: string): string {
    switch (tipo) {
      case 'INCREMENTO':
        return 'Leitura (+1)';
      case 'AJUSTE':
        return 'Quantidade definida';
      case 'DECREMENTO':
        return 'Redução (-1)';
      case 'CONFIRMACAO_ZERO':
        return 'Confirmação zero';
      default:
        return tipo;
    }
  }

  formatarOrigemMovimento(origem: string | null): string {
    switch (origem) {
      case 'CAMERA':
        return 'Câmera';
      case 'COLETOR':
        return 'Leitor BT/USB';
      case 'MANUAL':
        return 'Manual';
      default:
        return origem ?? '—';
    }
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
