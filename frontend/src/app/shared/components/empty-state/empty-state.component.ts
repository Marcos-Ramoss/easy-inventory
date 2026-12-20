import { CommonModule } from '@angular/common';
import { Component, EventEmitter, Input, Output } from '@angular/core';
import { ButtonModule } from 'primeng/button';

export type EmptyStateTema = 'primary' | 'success' | 'warning';

@Component({
  selector: 'app-empty-state',
  standalone: true,
  imports: [CommonModule, ButtonModule],
  template: `
    <div class="ei-empty-state flex flex-column align-items-center text-center py-5 px-3">
      <div class="ei-empty-halo mb-3" [ngClass]="'ei-empty-halo-' + tema">
        <div class="ei-empty-icon-box">
          <i [class]="icone"></i>
        </div>
      </div>

      <h3 class="m-0 text-lg font-bold text-900">{{ titulo }}</h3>
      @if (descricao) {
        <p class="mt-2 mb-0 text-sm text-600 max-w-28rem line-height-3">
          {{ descricao }}
        </p>
      }

      @if (acaoLabel) {
        <div class="mt-4">
          <p-button
            [label]="acaoLabel"
            [icon]="acaoIcone"
            [disabled]="acaoDesabilitada"
            size="small"
            (onClick)="acaoClique.emit()" />
        </div>
      }
    </div>
  `,
  styles: [`
    .ei-empty-halo {
      width: 76px;
      height: 76px;
      border-radius: 999px;
      display: flex;
      align-items: center;
      justify-content: center;
      animation: ei-float 3.2s ease-in-out infinite;
    }

    .ei-empty-halo-primary {
      background: radial-gradient(circle, rgba(37, 99, 235, 0.16) 0%, rgba(6, 182, 212, 0.06) 70%, transparent 100%);
      color: #2563eb;
    }

    .ei-empty-halo-success {
      background: radial-gradient(circle, rgba(16, 185, 129, 0.18) 0%, rgba(16, 185, 129, 0.04) 70%, transparent 100%);
      color: #10b981;
    }

    .ei-empty-halo-warning {
      background: radial-gradient(circle, rgba(245, 158, 11, 0.18) 0%, rgba(245, 158, 11, 0.04) 70%, transparent 100%);
      color: #d97706;
    }

    .ei-empty-icon-box {
      width: 52px;
      height: 52px;
      border-radius: 16px;
      background: #ffffff;
      box-shadow: 0 8px 20px -6px rgba(15, 23, 42, 0.16);
      display: flex;
      align-items: center;
      justify-content: center;

      i {
        font-size: 1.55rem;
      }
    }

    @keyframes ei-float {
      0%, 100% {
        transform: translateY(0px);
      }
      50% {
        transform: translateY(-5px);
      }
    }
  `]
})
export class EmptyStateComponent {
  @Input({ required: true }) titulo!: string;
  @Input() descricao = '';
  @Input() icone = 'pi pi-inbox';
  @Input() tema: EmptyStateTema = 'primary';
  @Input() acaoLabel = '';
  @Input() acaoIcone = 'pi pi-plus';
  @Input() acaoDesabilitada = false;
  @Output() acaoClique = new EventEmitter<void>();
}
