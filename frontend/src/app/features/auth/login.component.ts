import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { ButtonModule } from 'primeng/button';
import { CardModule } from 'primeng/card';
import { InputTextModule } from 'primeng/inputtext';
import { MessageModule } from 'primeng/message';
import { PasswordModule } from 'primeng/password';
import { AuthService } from '../../core/auth/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [ReactiveFormsModule, CardModule, InputTextModule, PasswordModule, ButtonModule, MessageModule],
  template: `
    <div class="min-h-screen flex align-items-center justify-content-center p-3 surface-ground">
      <div class="w-full" style="max-width: 420px;">
        <p-card>
          <ng-template pTemplate="header">
            <div class="text-center pt-4 px-4">
              <i class="pi pi-box text-primary text-4xl mb-2"></i>
              <h1 class="text-2xl font-bold m-0 text-900">Easy Inventory</h1>
              <p class="text-600 text-sm mt-1 mb-0">Controle de Inventário Físico</p>
            </div>
          </ng-template>

          <form [formGroup]="form" (ngSubmit)="entrar()" class="flex flex-column gap-3">
            @if (erro()) {
              <p-message severity="error" [text]="erro()!" styleClass="w-full" />
            }

            <div class="flex flex-column gap-2">
              <label for="email" class="font-medium text-sm">E-mail</label>
              <input
                id="email"
                type="email"
                pInputText
                formControlName="email"
                placeholder="usuario@empresa.com"
                class="w-full"
                autocomplete="email" />
            </div>

            <div class="flex flex-column gap-2">
              <label for="senha" class="font-medium text-sm">Senha</label>
              <p-password
                inputId="senha"
                formControlName="senha"
                [feedback]="false"
                [toggleMask]="true"
                styleClass="w-full"
                inputStyleClass="w-full"
                placeholder="Digite sua senha" />
            </div>

            <p-button
              type="submit"
              label="Entrar"
              icon="pi pi-sign-in"
              [loading]="carregando()"
              [disabled]="form.invalid || carregando()"
              styleClass="w-full mt-2" />
          </form>
        </p-card>
      </div>
    </div>
  `
})
export class LoginComponent {
  private readonly fb = inject(FormBuilder);
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  readonly carregando = signal(false);
  readonly erro = signal<string | null>(null);

  readonly form = this.fb.nonNullable.group({
    email: ['', [Validators.required, Validators.email]],
    senha: ['', [Validators.required]]
  });

  entrar(): void {
    if (this.form.invalid) return;

    this.carregando.set(true);
    this.erro.set(null);

    this.authService.login(this.form.getRawValue()).subscribe({
      next: (res) => {
        this.carregando.set(false);
        const destino = res.usuario.perfil === 'OPERADOR' ? '/contagem' : '/dashboard';
        this.router.navigate([destino]);
      },
      error: (err) => {
        this.carregando.set(false);
        this.erro.set(err?.error?.message ?? 'Não foi possível autenticar. Verifique suas credenciais.');
      }
    });
  }
}
