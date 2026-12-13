import { Routes } from '@angular/router';
import { authGuard } from './core/auth/auth.guard';
import { roleGuard } from './core/auth/role.guard';
import { AppShellComponent } from './core/layout/app-shell.component';
import { LoginComponent } from './modules/auth/components/login/login.component';
import { ContagemMobileComponent } from './modules/contagem/components/contagem-mobile/contagem-mobile.component';
import { DashboardComponent } from './modules/dashboard/components/dashboard/dashboard.component';
import { UsuariosEmpresaComponent } from './modules/empresa/components/usuarios-empresa/usuarios-empresa.component';
import { ImportacaoInventarioComponent } from './modules/inventario/components/importacao-inventario/importacao-inventario.component';
import { InventariosComponent } from './modules/inventario/components/inventarios/inventarios.component';

export const routes: Routes = [
  { path: 'login', component: LoginComponent },
  {
    path: '',
    component: AppShellComponent,
    canActivate: [authGuard],
    children: [
      {
        path: 'dashboard',
        component: DashboardComponent,
        canActivate: [roleGuard],
        data: { roles: ['ADMIN', 'SUPERVISOR'] }
      },
      {
        path: 'inventarios',
        component: InventariosComponent,
        canActivate: [roleGuard],
        data: { roles: ['ADMIN', 'SUPERVISOR'] }
      },
      {
        path: 'inventarios/:id',
        component: ImportacaoInventarioComponent,
        canActivate: [roleGuard],
        data: { roles: ['ADMIN', 'SUPERVISOR'] }
      },
      {
        path: 'usuarios',
        component: UsuariosEmpresaComponent,
        canActivate: [roleGuard],
        data: { roles: ['ADMIN', 'SUPERVISOR'] }
      },
      {
        path: 'contagem',
        component: ContagemMobileComponent,
        canActivate: [roleGuard],
        data: { roles: ['ADMIN', 'SUPERVISOR', 'OPERADOR'] }
      },
      { path: '', redirectTo: 'dashboard', pathMatch: 'full' }
    ]
  },
  { path: '**', redirectTo: 'login' }
];
