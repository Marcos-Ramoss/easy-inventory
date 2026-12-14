import { Routes } from '@angular/router';
import { authGuard } from './core/auth/auth.guard';
import { roleGuard } from './core/auth/role.guard';
import { AppShellComponent } from './core/layout/app-shell.component';
import { LoginComponent } from './modules/auth/components/login/login.component';

export const routes: Routes = [
  { path: 'login', component: LoginComponent },
  {
    path: '',
    component: AppShellComponent,
    canActivate: [authGuard],
    children: [
      {
        path: 'dashboard',
        loadComponent: () =>
          import('./modules/dashboard/components/dashboard/dashboard.component').then((m) => m.DashboardComponent),
        canActivate: [roleGuard],
        data: { roles: ['ADMIN', 'SUPERVISOR'] }
      },
      {
        path: 'inventarios',
        loadComponent: () =>
          import('./modules/inventario/components/inventarios/inventarios.component').then(
            (m) => m.InventariosComponent
          ),
        canActivate: [roleGuard],
        data: { roles: ['ADMIN', 'SUPERVISOR'] }
      },
      {
        path: 'inventarios/:id',
        loadComponent: () =>
          import('./modules/inventario/components/importacao-inventario/importacao-inventario.component').then(
            (m) => m.ImportacaoInventarioComponent
          ),
        canActivate: [roleGuard],
        data: { roles: ['ADMIN', 'SUPERVISOR'] }
      },
      {
        path: 'clientes',
        loadComponent: () =>
          import('./modules/cliente/components/clientes/clientes.component').then((m) => m.ClientesComponent),
        canActivate: [roleGuard],
        data: { roles: ['ADMIN'] }
      },
      {
        path: 'usuarios',
        loadComponent: () =>
          import('./modules/cliente/components/usuarios-cliente/usuarios-cliente.component').then(
            (m) => m.UsuariosClienteComponent
          ),
        canActivate: [roleGuard],
        data: { roles: ['ADMIN', 'SUPERVISOR'] }
      },
      {
        path: 'contagem',
        loadComponent: () =>
          import('./modules/contagem/components/contagem-mobile/contagem-mobile.component').then(
            (m) => m.ContagemMobileComponent
          ),
        canActivate: [roleGuard],
        data: { roles: ['ADMIN', 'SUPERVISOR', 'OPERADOR'] }
      },
      { path: '', redirectTo: 'dashboard', pathMatch: 'full' }
    ]
  },
  { path: '**', redirectTo: 'login' }
];
