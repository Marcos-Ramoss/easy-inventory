import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';
import { environment } from '../../../environments/environment';
import { LoginRequest, LoginResponse, UsuarioResumo } from './auth.models';

const STORAGE_TOKEN_KEY = 'easy_inventory_token';
const STORAGE_USER_KEY = 'easy_inventory_user';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);

  private readonly usuarioSignal = signal<UsuarioResumo | null>(this.carregarUsuarioSalvo());
  readonly usuario = this.usuarioSignal.asReadonly();
  readonly autenticado = computed(() => !!this.obterToken() && !!this.usuarioSignal());

  login(payload: LoginRequest): Observable<LoginResponse> {
    return this.http.post<LoginResponse>(`${environment.apiUrl}/auth/login`, payload).pipe(
      tap((res) => {
        localStorage.setItem(STORAGE_TOKEN_KEY, res.token);
        localStorage.setItem(STORAGE_USER_KEY, JSON.stringify(res.usuario));
        this.usuarioSignal.set(res.usuario);
      })
    );
  }

  logout(): void {
    localStorage.removeItem(STORAGE_TOKEN_KEY);
    localStorage.removeItem(STORAGE_USER_KEY);
    this.usuarioSignal.set(null);
    this.router.navigate(['/login']);
  }

  obterToken(): string | null {
    return localStorage.getItem(STORAGE_TOKEN_KEY);
  }

  private carregarUsuarioSalvo(): UsuarioResumo | null {
    const raw = localStorage.getItem(STORAGE_USER_KEY);
    if (!raw) return null;
    try {
      return JSON.parse(raw) as UsuarioResumo;
    } catch {
      return null;
    }
  }
}
