import { CommonModule } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ButtonModule } from 'primeng/button';
import { CardModule } from 'primeng/card';
import { DialogModule } from 'primeng/dialog';
import { DropdownModule } from 'primeng/dropdown';
import { InputTextModule } from 'primeng/inputtext';
import { MessageModule } from 'primeng/message';
import { SkeletonModule } from 'primeng/skeleton';
import { TagModule } from 'primeng/tag';
import {
  ItemContagemCegaDto,
  MinhaContagemDto,
  OrigemMovimentoContagem,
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
  private readonly contagemService = inject(ContagemService);

  readonly minhasContagens = signal<MinhaContagemDto[]>([]);
  readonly itens = signal<ItemContagemCegaDto[]>([]);
  readonly itemSelecionadoId = signal<string | null>(null);
  readonly carregandoLista = signal(true);
  readonly carregandoItens = signal(false);
  readonly salvando = signal(false);
  readonly erro = signal<string | null>(null);
  readonly feedback = signal<string | null>(null);

  contagemSelecionadaId: string | null = null;
  codigoDigitado = '';
  quantidadeManual = '';
  scannerVisivel = false;

  readonly contagemSelecionada = computed(() =>
    this.minhasContagens().find((c) => c.contagemId === this.contagemSelecionadaId) ?? null
  );

  readonly itemSelecionado = computed(() =>
    this.itens().find((i) => i.contagemItemId === this.itemSelecionadoId()) ?? null
  );

  readonly progressoTexto = computed(() => {
    const total = this.itens().length;
    const contados = this.itens().filter((i) => i.quantidadeContada !== null).length;
    return `${contados}/${total} registrados`;
  });

  ngOnInit(): void {
    this.carregarMinhasContagens();
  }

  carregarMinhasContagens(): void {
    this.carregandoLista.set(true);
    this.erro.set(null);

    this.contagemService.minhas().subscribe({
      next: (lista) => {
        this.minhasContagens.set(lista);
        this.carregandoLista.set(false);
        if (lista.length > 0 && !this.contagemSelecionadaId) {
          this.contagemSelecionadaId = lista[0].contagemId;
          this.carregarItens(lista[0].contagemId);
        }
      },
      error: () => {
        this.carregandoLista.set(false);
        this.erro.set('Não foi possível carregar suas contagens.');
      }
    });
  }

  aoTrocarContagem(contagemId: string): void {
    this.contagemSelecionadaId = contagemId;
    this.itemSelecionadoId.set(null);
    this.carregarItens(contagemId);
  }

  recarregarAtual(): void {
    if (this.contagemSelecionadaId) {
      this.carregarItens(this.contagemSelecionadaId);
    }
  }

  carregarItens(contagemId: string): void {
    this.carregandoItens.set(true);
    this.erro.set(null);

    this.contagemService.listarItensCegos(contagemId).subscribe({
      next: (lista) => {
        this.itens.set(lista);
        this.carregandoItens.set(false);
        if (lista.length > 0 && !this.itemSelecionadoId()) {
          this.itemSelecionadoId.set(lista[0].contagemItemId);
        }
      },
      error: (err) => {
        this.carregandoItens.set(false);
        this.erro.set(err?.error?.message ?? 'Erro ao carregar os itens da contagem.');
      }
    });
  }

  selecionarItem(item: ItemContagemCegaDto): void {
    this.itemSelecionadoId.set(item.contagemItemId);
    this.quantidadeManual = item.quantidadeContada !== null ? String(item.quantidadeContada) : '';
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

  private processarCodigoLido(codigo: string, origem: OrigemMovimentoContagem): void {
    const encontrado = this.itens().find((i) => i.codigoBarras === codigo);
    if (!encontrado) {
      this.erro.set(`Código "${codigo}" não pertence à sua lista nesta etapa.`);
      return;
    }
    this.selecionarItem(encontrado);
    this.registrarMovimento(encontrado, 'INCREMENTO', 1, origem);
  }

  aplicarAjusteManual(item: ItemContagemCegaDto): void {
    const valor = Number(this.quantidadeManual);
    if (!Number.isInteger(valor) || valor < 0) {
      this.erro.set('Informe uma quantidade inteira não negativa.');
      return;
    }
    this.registrarMovimento(item, 'AJUSTE', valor, 'MANUAL');
  }

  registrarMovimento(
    item: ItemContagemCegaDto,
    tipo: TipoMovimentoContagem,
    delta: number,
    origem: OrigemMovimentoContagem = 'MANUAL'
  ): void {
    if (!this.contagemSelecionadaId) return;

    this.salvando.set(true);
    this.erro.set(null);
    this.feedback.set(null);

    this.contagemService
      .registrarMovimento(this.contagemSelecionadaId, item.contagemItemId, tipo, delta, origem)
      .subscribe({
        next: (res) => {
          this.salvando.set(false);
          this.itens.update((lista) =>
            lista.map((i) =>
              i.contagemItemId === res.contagemItemId
                ? { ...i, quantidadeContada: res.quantidadeNova, status: res.statusItem }
                : i
            )
          );
          this.quantidadeManual = String(res.quantidadeNova);
          this.feedback.set(`${item.produto}: ${res.quantidadeNova} un registradas.`);
          if (navigator.vibrate) navigator.vibrate(40);
        },
        error: (err) => {
          this.salvando.set(false);
          this.erro.set(err?.error?.message ?? 'Erro ao registrar movimento.');
        }
      });
  }
}
