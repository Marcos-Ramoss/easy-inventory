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
  templateUrl: './contagem-mobile.component.html',
  styleUrl: './contagem-mobile.component.scss'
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
