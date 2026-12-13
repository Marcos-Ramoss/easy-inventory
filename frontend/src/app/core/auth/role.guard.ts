import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { PerfilUsuario } from '../../modules/auth/models/auth.models';
import { AuthService } from '../../modules/auth/services/auth.service';

export const roleGuard: CanActivateFn = (route) => {
  const authService = inject(AuthService);
  const router = inject(Router);
  const usuario = authService.usuario();

  if (!usuario) {
    return router.createUrlTree(['/login']);
  }

  const allowedRoles = (route.data?.['roles'] as PerfilUsuario[] | undefined) ?? [];
  if (allowedRoles.length === 0 || allowedRoles.includes(usuario.perfil)) {
    return true;
  }

  const fallback = usuario.perfil === 'OPERADOR' ? '/contagem' : '/dashboard';
  return router.createUrlTree([fallback]);
};
