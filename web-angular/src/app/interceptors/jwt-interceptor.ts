import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { environment } from '../../environments/environment';
import { Auth } from '../services/auth';

// Ajoute le JWT à chaque requête envoyée à notre API
export const jwtInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(Auth);
  const token = auth.token;

  if (!token || !req.url.startsWith(environment.apiUrl)) return next(req);

  const requete = req.clone({ setHeaders: { Authorization: `Bearer ${token}` } });
  return next(requete).pipe(
    catchError((erreur: HttpErrorResponse) => {
      // 401 : le token n'est plus accepté, on retourne à la connexion
      if (erreur.status === 401) auth.logout();
      return throwError(() => erreur);
    })
  );
};
