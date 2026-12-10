import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { Auth, Role } from '../services/auth';

export const roleGuard = (roleAttendu: Role): CanActivateFn => () => {
  const auth = inject(Auth);
  const router = inject(Router);
  const role = auth.role;

  if (role === roleAttendu) return true;

  // Pas connecté -> connexion ; mauvais rôle -> son propre espace
  return router.createUrlTree([role ? auth.accueil(role) : '/connexion']);
};
