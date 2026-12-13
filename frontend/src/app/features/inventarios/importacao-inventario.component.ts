import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { ButtonModule } from 'primeng/button';
import { CardModule } from 'primeng/card';
import { FileSelectEvent, FileUploadModule } from 'primeng/fileupload';
import { MessageModule } from 'primeng/message';
import { TableModule } from 'primeng/table';
import { TagModule } from 'primeng/tag';
import {
  ImportacaoPreviewDto,
  InventarioDetalheDto,
  InventarioService
} from '../../core/services/inventario.service';

@Component({
  selector: 'app-importacao-inventario',
  standalone: true,
  imports: [
    CommonModule,
    RouterLink,
    CardModule,
    ButtonModule,
    TagModule,
    TableModule,
    FileUploadModule,
    MessageModule
  ],
  template: `
    <div class="flex flex-column gap-4">
      <div class="flex justify-content-between align-items-center flex-wrap gap-2">
        <div class="flex align-items-center gap-2">
          <p-button icon="pi pi-arrow-left" [text]="true" routerLink="/inventarios" />
          <div>
            <h2 class="m-0 text-2xl font-bold text-900">{{ detalhe()?.resumo?.descricao ?? 'Inventário' }}</h2>
            <span class="text-sm text-600">Importação de estoque esperado e publicação</span>
          </div>
        </div>

        @if (detalhe(); as det) {
          <div class="flex align-items-center gap-2">
            <p-tag [value]="det.resumo.status" [severity]="det.resumo.status === 'PUBLICADO' ? 'success' : 'info'" />
            @if (det.resumo.status === 'RASCUNHO') {
              <p-button
                label="Publicar inventário"
                icon="pi pi-lock"
                severity="success"
                [loading]="publicando()"
                [disabled]="det.itens.length === 0 || publicando()"
                (onClick)="publicar()" />
            }
          </div>
        }
      </div>

      @if (mensagemSucesso()) {
        <p-message severity="success" [text]="mensagemSucesso()!" styleClass="w-full" />
      }
      @if (erro()) {
        <p-message severity="error" [text]="erro()!" styleClass="w-full" />
      }

      @if (detalhe()?.resumo?.status === 'RASCUNHO') {
        <p-card header="Importar planilha Excel (.xlsx)">
          <div class="flex flex-column gap-3">
            <p class="text-sm text-600 m-0">
              Colunas esperadas: <strong>Código de barras</strong>, <strong>SKU</strong> (opcional),
              <strong>Produto</strong>, <strong>Quantidade esperada</strong>, <strong>Local</strong> (opcional).
            </p>

            <div class="flex align-items-center gap-3 flex-wrap">
              <p-fileUpload
                mode="basic"
                chooseLabel="Selecionar arquivo .xlsx"
                accept=".xlsx"
                [auto]="false"
                (onSelect)="aoSelecionarArquivo($event)" />

              @if (preview(); as prev) {
                <p-button
                  label="Confirmar importação"
                  icon="pi pi-check"
                  severity="primary"
                  [loading]="confirmando()"
                  [disabled]="prev.linhasComErro > 0 || confirmando()"
                  (onClick)="confirmar()" />
              }
            </div>

            @if (preview(); as prev) {
              <div class="flex gap-2 flex-wrap">
                <p-tag [value]="'Total: ' + prev.totalLinhas" severity="info" />
                <p-tag [value]="'Válidas: ' + prev.linhasValidas" severity="success" />
                @if (prev.linhasComErro > 0) {
                  <p-tag [value]="'Erros: ' + prev.linhasComErro" severity="danger" />
                }
              </div>

              <p-table [value]="prev.linhas" [paginator]="true" [rows]="10" styleClass="p-datatable-sm">
                <ng-template pTemplate="header">
                  <tr>
                    <th>Linha</th>
                    <th>Código de barras</th>
                    <th>Produto</th>
                    <th>Local</th>
                    <th>Qtd. Esperada</th>
                    <th>Validação</th>
                  </tr>
                </ng-template>
                <ng-template pTemplate="body" let-linha>
                  <tr>
                    <td>{{ linha.numeroLinha }}</td>
                    <td>{{ linha.codigoBarras }}</td>
                    <td>{{ linha.produto }}</td>
                    <td>{{ linha.local || '—' }}</td>
                    <td>{{ linha.quantidadeEsperada ?? '—' }}</td>
                    <td>
                      @if (linha.valida) {
                        <p-tag value="Válida" severity="success" />
                      } @else {
                        <p-tag [value]="linha.erro" severity="danger" />
                      }
                    </td>
                  </tr>
                </ng-template>
              </p-table>
            }
          </div>
        </p-card>
      }

      <p-card [header]="'Itens congelados / importados (' + (detalhe()?.itens?.length ?? 0) + ')'">
        <p-table [value]="detalhe()?.itens ?? []" [paginator]="true" [rows]="15" styleClass="p-datatable-sm">
          <ng-template pTemplate="header">
            <tr>
              <th>Produto</th>
              <th>Qtd. Esperada</th>
              <th>Etapa Atual</th>
              <th>Status</th>
            </tr>
          </ng-template>
          <ng-template pTemplate="body" let-item>
            <tr>
              <td class="font-medium">{{ item.descricaoSnapshot }}</td>
              <td>{{ item.quantidadeOriginal }}</td>
              <td>{{ item.etapaAtual ?? '—' }}</td>
              <td><p-tag [value]="item.status" severity="info" /></td>
            </tr>
          </ng-template>
          <ng-template pTemplate="emptymessage">
            <tr>
              <td colspan="4" class="text-center text-600 py-4">
                Nenhum item importado ainda. Selecione uma planilha .xlsx acima.
              </td>
            </tr>
          </ng-template>
        </p-table>
      </p-card>
    </div>
  `
})
export class ImportacaoInventarioComponent implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly inventarioService = inject(InventarioService);

  readonly detalhe = signal<InventarioDetalheDto | null>(null);
  readonly preview = signal<ImportacaoPreviewDto | null>(null);
  readonly confirmando = signal(false);
  readonly publicando = signal(false);
  readonly erro = signal<string | null>(null);
  readonly mensagemSucesso = signal<string | null>(null);

  private inventarioId = '';
  private arquivoSelecionado: File | null = null;

  ngOnInit(): void {
    this.inventarioId = this.route.snapshot.paramMap.get('id') ?? '';
    this.carregarDetalhe();
  }

  carregarDetalhe(): void {
    if (!this.inventarioId) return;
    this.inventarioService.detalhar(this.inventarioId).subscribe({
      next: (det) => this.detalhe.set(det),
      error: () => this.erro.set('Não foi possível carregar os detalhes do inventário.')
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
        this.mensagemSucesso.set('Inventário publicado! Quantidades esperadas congeladas para a 1ª contagem.');
        this.carregarDetalhe();
      },
      error: (err) => {
        this.publicando.set(false);
        this.erro.set(err?.error?.message ?? 'Erro ao publicar inventário.');
      }
    });
  }
}
