import { CommonModule } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MessageService } from 'primeng/api';
import { ButtonModule } from 'primeng/button';
import { CardModule } from 'primeng/card';
import { CheckboxModule } from 'primeng/checkbox';
import { DialogModule } from 'primeng/dialog';
import { DropdownModule } from 'primeng/dropdown';
import { InputTextModule } from 'primeng/inputtext';
import { MessageModule } from 'primeng/message';
import { SkeletonModule } from 'primeng/skeleton';
import { TagModule } from 'primeng/tag';
import {
  ItemContagemCegaDto,
  MinhaContagemDto,
  TipoMovimentoContagem
} from '../../models/contagem.models';
import { ContagemService } from '../../services/contagem.service';
import { CameraScannerComponent } from '../camera-scanner/camera-scanner.component';

@Component({
  selector: 'app-contagem-mobile',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    CardModule,
    ButtonModule,
    CheckboxModule,
    DialogModule,
    DropdownModule,
    InputTextModule,
    MessageModule,
    SkeletonModule,
    TagModule,
    CameraScannerComponent
  ],
  templateUrl: './contagem-mobile.component.html',
  styleUrl: './contagem-mobile.component.scss'
})
export class ContagemMobileComponent implements OnInit {
  private static readonly CHAVE_PULAR_CONFIRMACAO = 'easy_inventory_pular_confirmacao_definir';

  private readonly contagemService = inject(ContagemService);
  private readonly messageService = inject(MessageService);

  readonly minhasContagens = signal<MinhaContagemDto[]>([]);
  readonly itens = signal<ItemContagemCegaDto[]>([]);
  readonly itemSelecionadoId = signal<string | null>(null);
  readonly carregandoLista = signal(true);
  readonly carregandoItens = signal(false);
  readonly salvando = signal(false);
  readonly pegandoId = signal<string | null>(null);
  readonly finalizando = signal(false);

  readonly rodadaSelecionadaId = signal<string | null>(null);
  readonly exigirConfirmacao = signal<boolean>(
    localStorage.getItem(ContagemMobileComponent.CHAVE_PULAR_CONFIRMACAO) !== 'true'
  );
  codigoDigitado = '';
  quantidadeManual = '';
  scannerVisivel = false;
  confirmacaoDefinirVisivel = false;
  naoPerguntarNovamente = false;
  itemPendenteConfirmacao: ItemContagemCegaDto | null = null;
  valorPendenteConfirmacao = 0;

  readonly rodadaSelecionada = computed(() =>
    this.minhasContagens().find((c) => c.rodadaId === this.rodadaSelecionadaId()) ?? null
  );

  readonly itemSelecionado = computed(() =>
    this.itens().find((i) => i.contagemId === this.itemSelecionadoId()) ?? null
  );

  readonly meusItens = computed(() =>
    this.itens().filter((i) => !i.disponivel)
  );

  readonly itensDisponiveis = computed(() =>
    this.itens().filter((i) => i.disponivel)
  );

  readonly todosContados = computed(() =>
    this.meusItens().length > 0 && this.meusItens().every((i) => i.quantidade !== null)
  );

  readonly progressoTexto = computed(() => {
    const meus = this.meusItens();
    const contados = meus.filter((i) => i.quantidade !== null).length;
    return `${contados}/${meus.length} registrados`;
  });

  ngOnInit(): void {
    this.carregarMinhasContagens();
  }

  carregarMinhasContagens(): void {
    this.carregandoLista.set(true);

    this.contagemService.minhas().subscribe({
      next: (lista) => {
        this.minhasContagens.set(lista);
        this.carregandoLista.set(false);
        if (lista.length > 0 && !this.rodadaSelecionadaId()) {
          const inicial = lista.find((c) => !c.minhaContagemFinalizada && !c.rodadaFechada) ?? lista[0];
          this.rodadaSelecionadaId.set(inicial.rodadaId);
          this.carregarItens(inicial.rodadaId);
        }
      },
      error: () => {
        this.carregandoLista.set(false);
        this.messageService.add({
          severity: 'error',
          summary: 'Erro',
          detail: 'Não foi possível carregar suas contagens.'
        });
      }
    });
  }

  aoTrocarRodada(rodadaId: string): void {
    this.rodadaSelecionadaId.set(rodadaId);
    this.itemSelecionadoId.set(null);
    this.carregarItens(rodadaId);
  }

  carregarItens(rodadaId: string): void {
    this.carregandoItens.set(true);

    this.contagemService.listarItensCegos(rodadaId).subscribe({
      next: (lista) => {
        this.itens.set(lista);
        this.carregandoItens.set(false);
        const meus = lista.filter((i) => !i.disponivel);
        if (meus.length > 0 && !this.itemSelecionadoId()) {
          const proximoPendente = meus.find((i) => i.quantidade === null) ?? meus[0];
          this.selecionarItem(proximoPendente);
        }
      },
      error: (err) => {
        this.carregandoItens.set(false);
        this.messageService.add({
          severity: 'error',
          summary: 'Erro',
          detail: err?.error?.message ?? 'Erro ao carregar os itens da contagem.'
        });
      }
    });
  }

  selecionarItem(item: ItemContagemCegaDto): void {
    this.itemSelecionadoId.set(item.contagemId);
    this.quantidadeManual = item.quantidade !== null ? String(item.quantidade) : '';
  }

  buscarPorCodigo(): void {
    const codigo = this.codigoDigitado.trim();
    if (!codigo) return;
    this.codigoDigitado = '';
    this.processarCodigoLido(codigo, 'COLETOR');
  }

  aoLerCodigoPelaCamera(codigo: string): void {
    this.scannerVisivel = false;
    this.processarCodigoLido(codigo, 'CAMERA');
  }

  private processarCodigoLido(codigo: string, origem: string): void {
    const encontrado = this.itens().find((i) => i.codigo === codigo);
    if (!encontrado) {
      this.messageService.add({
        severity: 'error',
        summary: 'Código não encontrado',
        detail: `Código "${codigo}" não está disponível para você nesta rodada.`
      });
      return;
    }
    this.selecionarItem(encontrado);
    if (encontrado.disponivel) {
      this.messageService.add({
        severity: 'info',
        summary: 'Item disponível',
        detail: `Toque em "Pegar item" para assumir ${encontrado.nome} antes de contar.`
      });
      return;
    }
    this.registrarMovimento(encontrado, 'INCREMENTO', 1, origem);
  }

  pegarItem(item: ItemContagemCegaDto, event?: Event): void {
    event?.stopPropagation();
    const rodadaId = this.rodadaSelecionadaId();
    if (!rodadaId || this.pegandoId()) return;

    this.pegandoId.set(item.contagemId);
    this.contagemService.pegarItem(rodadaId, item.contagemId).subscribe({
      next: (atualizado) => {
        this.pegandoId.set(null);
        this.itens.update((lista) =>
          lista.map((i) => (i.contagemId === atualizado.contagemId ? atualizado : i))
        );
        this.selecionarItem(atualizado);
        this.messageService.add({
          severity: 'success',
          summary: 'Item assumido',
          detail: `${atualizado.nome} adicionado à sua lista.`
        });
      },
      error: (err) => {
        this.pegandoId.set(null);
        this.messageService.add({
          severity: 'error',
          summary: 'Indisponível',
          detail: err?.error?.message ?? 'Este item já foi pego por outro operador.'
        });
        this.carregarItens(rodadaId);
      }
    });
  }

  aplicarAjusteManual(item: ItemContagemCegaDto): void {
    const texto = String(this.quantidadeManual ?? '').trim();
    if (texto === '') {
      this.messageService.add({
        severity: 'warn',
        summary: 'Atenção',
        detail: 'Informe a quantidade contada.'
      });
      return;
    }
    const valor = Number(texto);
    if (!Number.isInteger(valor) || valor < 0) {
      this.messageService.add({
        severity: 'warn',
        summary: 'Atenção',
        detail: 'Informe uma quantidade inteira não negativa.'
      });
      return;
    }
    if (!this.exigirConfirmacao()) {
      this.registrarMovimento(item, 'AJUSTE', valor, 'MANUAL');
      return;
    }
    this.itemPendenteConfirmacao = item;
    this.valorPendenteConfirmacao = valor;
    this.naoPerguntarNovamente = false;
    this.confirmacaoDefinirVisivel = true;
  }

  alterarExigirConfirmacao(exigir: boolean): void {
    this.exigirConfirmacao.set(exigir);
    localStorage.setItem(ContagemMobileComponent.CHAVE_PULAR_CONFIRMACAO, exigir ? 'false' : 'true');
  }

  confirmarDefinir(): void {
    const item = this.itemPendenteConfirmacao;
    const valor = this.valorPendenteConfirmacao;
    if (!item) return;

    if (this.naoPerguntarNovamente) {
      this.alterarExigirConfirmacao(false);
    }
    this.confirmacaoDefinirVisivel = false;
    this.itemPendenteConfirmacao = null;
    this.registrarMovimento(item, 'AJUSTE', valor, 'MANUAL');
  }

  cancelarConfirmacaoDefinir(): void {
    this.confirmacaoDefinirVisivel = false;
    this.itemPendenteConfirmacao = null;
  }

  registrarMovimento(
    item: ItemContagemCegaDto,
    tipo: TipoMovimentoContagem,
    delta: number,
    observacao?: string
  ): void {
    const rodadaId = this.rodadaSelecionadaId();
    if (!rodadaId) return;

    this.salvando.set(true);

    this.contagemService
      .registrarMovimento(rodadaId, item.contagemId, tipo, delta, observacao)
      .subscribe({
        next: (res) => {
          this.salvando.set(false);
          this.itens.update((lista) =>
            lista.map((i) =>
              i.contagemId === res.contagemId
                ? { ...i, quantidade: res.quantidadeNova, status: res.statusItem }
                : i
            )
          );
          this.quantidadeManual = String(res.quantidadeNova);
          this.messageService.add({
            severity: 'success',
            summary: 'Registrado',
            detail: `${item.nome}: ${res.quantidadeNova} un registradas.`
          });
          if (navigator.vibrate) navigator.vibrate(40);
          if (tipo === 'AJUSTE') {
            this.avancarParaProximoPendente(res.contagemId);
          }
        },
        error: (err) => {
          this.salvando.set(false);
          this.messageService.add({
            severity: 'error',
            summary: 'Erro',
            detail: err?.error?.message ?? 'Erro ao registrar quantidade.'
          });
        }
      });
  }

  private avancarParaProximoPendente(contagemAtualId: string): void {
    const lista = this.meusItens();
    const indiceAtual = lista.findIndex((i) => i.contagemId === contagemAtualId);
    const proximo =
      lista.slice(indiceAtual + 1).find((i) => i.quantidade === null) ??
      lista.slice(0, Math.max(0, indiceAtual)).find((i) => i.quantidade === null);

    if (proximo) {
      this.selecionarItem(proximo);
    }
  }

  finalizarMinhaContagem(): void {
    const rodadaId = this.rodadaSelecionadaId();
    if (!rodadaId) return;

    this.finalizando.set(true);

    this.contagemService.finalizarOperador(rodadaId).subscribe({
      next: (atualizada) => {
        this.finalizando.set(false);
        this.minhasContagens.update((lista) =>
          lista.map((c) => (c.rodadaId === atualizada.rodadaId ? atualizada : c))
        );
        this.messageService.add({
          severity: 'success',
          summary: 'Sucesso',
          detail: 'Contagem finalizada! Obrigado.'
        });
      },
      error: (err) => {
        this.finalizando.set(false);
        this.messageService.add({
          severity: 'error',
          summary: 'Erro',
          detail: err?.error?.message ?? 'Não foi possível finalizar a contagem.'
        });
      }
    });
  }
}
