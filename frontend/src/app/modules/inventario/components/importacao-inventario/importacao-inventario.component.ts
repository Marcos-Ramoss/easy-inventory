import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { ButtonModule } from 'primeng/button';
import { CardModule } from 'primeng/card';
import { DropdownModule } from 'primeng/dropdown';
import { FileSelectEvent, FileUploadModule } from 'primeng/fileupload';
import { MessageModule } from 'primeng/message';
import { TableModule } from 'primeng/table';
import { TagModule } from 'primeng/tag';
import { ContagemEtapaResumoDto } from '../../../contagem/models/contagem.models';
import { ContagemService } from '../../../contagem/services/contagem.service';
import { UsuarioEmpresaDto } from '../../../empresa/models/empresa.models';
import { EmpresaService } from '../../../empresa/services/empresa.service';
import { ImportacaoPreviewDto, InventarioDetalheDto } from '../../models/inventario.models';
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
    DropdownModule,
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
  readonly confirmando = signal(false);
  readonly publicando = signal(false);
  readonly atribuindo = signal(false);
  readonly erro = signal<string | null>(null);
  readonly mensagemSucesso = signal<string | null>(null);

  operadorSelecionadoId: string | null = null;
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
        if (det.resumo.status === 'PUBLICADO' || det.resumo.status === 'EM_CONTAGEM') {
          this.carregarContagensEOperadores(det.resumo.empresaId);
        }
      },
      error: () => this.erro.set('Não foi possível carregar os detalhes do inventário.')
    });
  }

  carregarContagensEOperadores(empresaId: string): void {
    this.contagemService.listarPorInventario(this.inventarioId).subscribe({
      next: (etapas) => this.etapasContagem.set(etapas)
    });
    this.empresaService.listarUsuarios(empresaId).subscribe({
      next: (usuarios) => {
        this.operadores.set(usuarios);
        const primeiroOperador = usuarios.find((u) => u.perfil === 'OPERADOR') ?? usuarios[0];
        if (primeiroOperador && !this.operadorSelecionadoId) {
          this.operadorSelecionadoId = primeiroOperador.usuarioId;
        }
      }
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
    if (!this.operadorSelecionadoId) return;
    this.atribuindo.set(true);
    this.erro.set(null);

    this.contagemService.atribuir(contagemId, { usuarioId: this.operadorSelecionadoId }).subscribe({
      next: (res) => {
        this.atribuindo.set(false);
        this.mensagemSucesso.set(`${res.totalItensAtribuidos} itens atribuídos ao operador com sucesso.`);
        const empresaId = this.detalhe()?.resumo.empresaId;
        if (empresaId) this.carregarContagensEOperadores(empresaId);
      },
      error: (err) => {
        this.atribuindo.set(false);
        this.erro.set(err?.error?.message ?? 'Erro ao atribuir contagem.');
      }
    });
  }
}
