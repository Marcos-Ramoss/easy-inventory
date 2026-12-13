import { Component, computed, inject, signal } from '@angular/core';
import { RouterLink, RouterOutlet } from '@angular/router';
import { MenuItem } from 'primeng/api';
import { ButtonModule } from 'primeng/button';
import { MenubarModule } from 'primeng/menubar';
import { SidebarModule } from 'primeng/sidebar';
import { TagModule } from 'primeng/tag';
import { AuthService } from '../core/auth/auth.service';

@Component({
  selector: 'app-shell',
  standalone: true,
  imports: [RouterOutlet, RouterLink, MenubarModule, SidebarModule, ButtonModule, TagModule],
  template: `
    <div class="min-h-screen flex flex-column">
      <p-menubar [model]="menuItems()" styleClass="border-noround border-x-none border-top-none px-3">
        <ng-template pTemplate="start">
          <div class="flex align-items-center gap-2 mr-3">
            <p-button
              icon="pi pi-bars"
              [text]="true"
              styleClass="md:hidden"
              (onClick)="menuMobileVisivel.set(true)"
              ariaLabel="Abrir menu" />
            <i class="pi pi-box text-primary text-xl"></i>
            <span class="font-bold text-lg text-900">Easy Inventory</span>
          </div>
        </ng-template>

        <ng-template pTemplate="end">
          <div class="flex align-items-center gap-2">
            @if (usuario(); as user) {
              <p-tag [value]="user.perfil" severity="info" class="hidden sm:inline-flex" />
              <span class="text-sm font-medium text-700 hidden md:inline">{{ user.nome }}</span>
            }
            <p-button
              icon="pi pi-sign-out"
              label="Sair"
              [text]="true"
              severity="secondary"
              size="small"
              (onClick)="sair()" />
          </div>
        </ng-template>
      </p-menubar>

      <p-sidebar [(visible)]="menuMobileVisivel" header="Navegação">
        <div class="flex flex-column gap-2">
          <p-button label="Dashboard" icon="pi pi-chart-bar" [text]="true" routerLink="/dashboard" (onClick)="menuMobileVisivel.set(false)" styleClass="w-full justify-content-start" />
          <p-button label="Inventários" icon="pi pi-list" [text]="true" routerLink="/inventarios" (onClick)="menuMobileVisivel.set(false)" styleClass="w-full justify-content-start" />
          <p-button label="Contagem Mobile" icon="pi pi-barcode" [text]="true" routerLink="/contagem" (onClick)="menuMobileVisivel.set(false)" styleClass="w-full justify-content-start" />
        </div>
      </p-sidebar>

      <main class="flex-1 p-3 md:p-4 max-w-screen-xl w-full mx-auto">
        <router-outlet />
      </main>
    </div>
  `
})
export class AppShellComponent {
  private readonly authService = inject(AuthService);

  readonly usuario = this.authService.usuario;
  readonly menuMobileVisivel = signal(false);

  readonly menuItems = computed<MenuItem[]>(() => [
    { label: 'Dashboard', icon: 'pi pi-chart-bar', routerLink: '/dashboard' },
    { label: 'Inventários', icon: 'pi pi-list', routerLink: '/inventarios' },
    { label: 'Contagem Mobile', icon: 'pi pi-barcode', routerLink: '/contagem' }
  ]);

  sair(): void {
    this.authService.logout();
  }
}
