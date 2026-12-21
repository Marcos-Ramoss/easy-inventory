import { Component, computed, inject, signal } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { ButtonModule } from 'primeng/button';
import { SidebarModule } from 'primeng/sidebar';
import { TagModule } from 'primeng/tag';
import { PerfilUsuario } from '../../modules/auth/models/auth.models';
import { AuthService } from '../../modules/auth/services/auth.service';

interface NavMenuItem {
  label: string;
  icon: string;
  route: string;
  roles: PerfilUsuario[];
}

const ALL_MENU_ITEMS: NavMenuItem[] = [
  { label: 'Dashboard', icon: 'pi pi-chart-bar', route: '/dashboard', roles: ['ADMIN', 'GERENTE'] },
  { label: 'Inventários', icon: 'pi pi-list', route: '/inventarios', roles: ['ADMIN', 'GERENTE'] },
  { label: 'Clientes', icon: 'pi pi-building', route: '/clientes', roles: ['ADMIN'] },
  { label: 'Usuários', icon: 'pi pi-users', route: '/usuarios', roles: ['ADMIN', 'GERENTE'] },
  { label: 'Modelo PDF', icon: 'pi pi-file-pdf', route: '/configuracao-pdf', roles: ['ADMIN', 'GERENTE'] },
  { label: 'Contagem Mobile', icon: 'pi pi-barcode', route: '/contagem', roles: ['ADMIN', 'GERENTE', 'OPERADOR'] }
];

@Component({
  selector: 'app-shell',
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive, SidebarModule, ButtonModule, TagModule],
  templateUrl: './app-shell.component.html',
  styleUrl: './app-shell.component.scss'
})
export class AppShellComponent {
  private readonly authService = inject(AuthService);

  readonly usuario = this.authService.usuario;
  readonly menuMobileVisivel = signal(false);

  readonly menuItems = computed<NavMenuItem[]>(() => {
    const perfil = this.usuario()?.perfil;
    if (!perfil) return [];
    return ALL_MENU_ITEMS.filter((item) => item.roles.includes(perfil));
  });

  sair(): void {
    this.authService.logout();
  }
}
