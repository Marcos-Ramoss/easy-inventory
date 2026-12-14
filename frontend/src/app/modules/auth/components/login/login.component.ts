import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { MessageService } from 'primeng/api';
import { ButtonModule } from 'primeng/button';
import { InputTextModule } from 'primeng/inputtext';
import { PasswordModule } from 'primeng/password';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [ReactiveFormsModule, InputTextModule, PasswordModule, ButtonModule],
  templateUrl: './login.component.html',
  styleUrl: './login.component.scss'
})
export class LoginComponent {
  private readonly fb = inject(FormBuilder);
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);
  private readonly messageService = inject(MessageService);

  readonly carregando = signal(false);

  readonly form = this.fb.nonNullable.group({
    email: ['', [Validators.required, Validators.email]],
    senha: ['', [Validators.required]]
  });

  entrar(): void {
    if (this.form.invalid || this.carregando()) return;

    this.carregando.set(true);

    this.authService.login(this.form.getRawValue()).subscribe({
      next: (res) => {
        this.carregando.set(false);
        const destino = res.usuario.perfil === 'OPERADOR' ? '/contagem' : '/dashboard';
        this.router.navigate([destino]);
      },
      error: (err) => {
        this.carregando.set(false);
        this.messageService.add({
          severity: 'error',
          summary: 'Falha no acesso',
          detail: err?.error?.message ?? 'Não foi possível autenticar. Verifique suas credenciais.'
        });
      }
    });
  }
}
