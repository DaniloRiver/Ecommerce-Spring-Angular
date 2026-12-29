import { inject } from '@angular/core';
import { CanActivateFn, CanMatchFn, Router } from '@angular/router';
import { AuthService } from './auth.service';

export const authGuard: CanActivateFn = (_route, state) => {
  const auth = inject(AuthService);
  return auth.token() !== null
    || inject(Router).createUrlTree(['/login'], { queryParams: { returnUrl: state.url } });
};

/** canMatch: quien no es ADMIN ni siquiera descarga el modulo de administracion. */
export const adminGuard: CanMatchFn = () => {
  const auth = inject(AuthService);
  return (auth.token() !== null && auth.isAdmin()) || inject(Router).createUrlTree(['/login']);
};
