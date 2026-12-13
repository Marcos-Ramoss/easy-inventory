import { Routes } from '@angular/router';
import { authGuard } from './core/auth/auth.guard';
import { LoginComponent } from './features/auth/login.component';
import { ContagemMobileComponent } from './features/contagem/contagem-mobile.component';
import { DashboardComponent } from './features/dashboard/dashboard.component';
import { ImportacaoInventarioComponent } from './features/inventarios/importacao-inventario.component';
import { InventariosComponent } from './features/inventarios/inventarios.component';
import { AppShellComponent } from './layout/app-shell.component';

export const routes: Routes = [
  { path: 'login', component: LoginComponent },
  {
    path: '',
    component: AppShellComponent,
    canActivate: [authGuard],
    children: [
      { path: 'dashboard', component: DashboardComponent },
      { path: 'inventarios', component: InventariosComponent },
      { path: 'inventarios/:id', component: ImportacaoInventarioComponent },
      { path: 'contagem', component: ContagemMobileComponent },
      { path: '', redirectTo: 'dashboard', pathMatch: 'full' }
    ]
  },
  { path: '**', redirectTo: 'login' }
];
