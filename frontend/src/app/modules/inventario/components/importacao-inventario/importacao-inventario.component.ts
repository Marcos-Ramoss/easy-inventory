import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { ButtonModule } from 'primeng/button';
import { CardModule } from 'primeng/card';
import { FileSelectEvent, FileUploadModule } from 'primeng/fileupload';
import { MessageModule } from 'primeng/message';
import { TableModule } from 'primeng/table';
import { TagModule } from 'primeng/tag';
import { ImportacaoPreviewDto, InventarioDetalheDto } from '../../models/inventario.models';
import { InventarioService } from '../../services/inventario.service';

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
  templateUrl: './importacao-inventario.component.html',
  styleUrl: './importacao-inventario.component.scss'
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
