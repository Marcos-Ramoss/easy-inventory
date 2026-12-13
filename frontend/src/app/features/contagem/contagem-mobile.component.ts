import { Component, computed, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ButtonModule } from 'primeng/button';
import { CardModule } from 'primeng/card';
import { InputTextModule } from 'primeng/inputtext';
import { TagModule } from 'primeng/tag';

interface ItemContagemCega {
  id: string;
  codigoBarras: string;
  produto: string;
  local: string;
  quantidadeContada: number | null;
}

@Component({
  selector: 'app-contagem-mobile',
  standalone: true,
  imports: [FormsModule, CardModule, ButtonModule, InputTextModule, TagModule],
  template: `
    <div class="flex flex-column gap-3 mx-auto" style="max-width: 480px;">
      <p-card>
        <div class="flex justify-content-between align-items-center mb-2">
          <span class="font-bold text-lg text-900">INV-0001 · 1ª Contagem</span>
          <p-tag [value]="progressoTexto()" severity="info" />
        </div>
        <p class="text-xs text-600 m-0">Modo cego ativo: saldos esperados ocultos</p>
      </p-card>

      <p-card>
        <div class="flex flex-column gap-3">
          <p-button
            label="Escanear pela câmera"
            icon="pi pi-camera"
            severity="primary"
            styleClass="w-full py-3 text-lg" />

          <div class="p-inputgroup">
            <input
              type="text"
              pInputText
              [(ngModel)]="codigoDigitado"
              (keyup.enter)="buscarPorCodigo()"
              placeholder="Código de barras ou leitor BT"
              class="p-inputtext-lg" />
            <p-button label="OK" (onClick)="buscarPorCodigo()" />
          </div>

          @if (itemSelecionado(); as item) {
            <div class="surface-100 border-round p-3 flex flex-column gap-3">
              <div class="flex justify-content-between align-items-center">
                <div>
                  <div class="font-bold text-900 text-lg">{{ item.produto }}</div>
                  <div class="text-xs text-600">{{ item.codigoBarras }} · {{ item.local }}</div>
                </div>
                <p-tag
                  [value]="item.quantidadeContada === null ? 'Não contado' : item.quantidadeContada + ' un'"
                  [severity]="item.quantidadeContada === null ? 'warning' : 'success'" />
              </div>

              <div class="flex align-items-center justify-content-center gap-3">
                <p-button icon="pi pi-minus" [rounded]="true" size="large" (onClick)="alterarQuantidade(-1)" />
                <span class="text-3xl font-bold text-900 px-3">{{ item.quantidadeContada ?? '—' }}</span>
                <p-button icon="pi pi-plus" [rounded]="true" size="large" (onClick)="alterarQuantidade(1)" />
              </div>

              <p-button
                label="Confirmar ausência física (Zero)"
                icon="pi pi-ban"
                [outlined]="true"
                severity="warning"
                styleClass="w-full"
                (onClick)="confirmarZero()" />
            </div>
          }
        </div>
      </p-card>

      <p-card header="Itens da minha lista">
        <div class="flex flex-column gap-2">
          @for (item of itens(); track item.id) {
            <div
              (click)="selecionarItem(item)"
              class="flex justify-content-between align-items-center p-2 border-round cursor-pointer hover:surface-100 border-1 surface-border">
              <div>
                <div class="font-medium text-900">{{ item.produto }}</div>
                <div class="text-xs text-500">{{ item.local }}</div>
              </div>
              <span class="font-bold text-lg" [class.text-500]="item.quantidadeContada === null">
                {{ item.quantidadeContada ?? '—' }}
              </span>
            </div>
          }
        </div>
      </p-card>
    </div>
  `
})
export class ContagemMobileComponent {
  codigoDigitado = '';

  readonly itens = signal<ItemContagemCega[]>([
    { id: '1', codigoBarras: '789000001', produto: 'Camiseta', local: 'A-01', quantidadeContada: 10 },
    { id: '2', codigoBarras: '789000002', produto: 'Calça Jeans', local: 'A-02', quantidadeContada: 20 },
    { id: '3', codigoBarras: '789000003', produto: 'Tênis', local: 'B-01', quantidadeContada: null }
  ]);

  readonly itemSelecionadoId = signal<string>('1');

  readonly itemSelecionado = computed(() =>
    this.itens().find((i) => i.id === this.itemSelecionadoId()) ?? null
  );

  readonly progressoTexto = computed(() => {
    const total = this.itens().length;
    const contados = this.itens().filter((i) => i.quantidadeContada !== null).length;
    return `${contados}/${total} registrados`;
  });

  selecionarItem(item: ItemContagemCega): void {
    this.itemSelecionadoId.set(item.id);
  }

  buscarPorCodigo(): void {
    const codigo = this.codigoDigitado.trim();
    if (!codigo) return;
    const encontrado = this.itens().find((i) => i.codigoBarras === codigo);
    if (encontrado) {
      this.itemSelecionadoId.set(encontrado.id);
      this.alterarQuantidade(1);
    }
    this.codigoDigitado = '';
  }

  alterarQuantidade(delta: number): void {
    const atualId = this.itemSelecionadoId();
    this.itens.update((lista) =>
      lista.map((item) => {
        if (item.id !== atualId) return item;
        const base = item.quantidadeContada ?? 0;
        const proximo = Math.max(0, base + delta);
        return { ...item, quantidadeContada: proximo };
      })
    );
  }

  confirmarZero(): void {
    const atualId = this.itemSelecionadoId();
    this.itens.update((lista) =>
      lista.map((item) => (item.id === atualId ? { ...item, quantidadeContada: 0 } : item))
    );
  }
}
