import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';
import { environment } from '../../environments/environment';

export type Role = 'CLIENT' | 'AGENT' | 'ADMIN';

// Réponse de POST /api/auth/login
export interface AuthResponse {
  token: string;
  type: Role;
  id: number;
  nomComplet: string;
  email: string;
}

@Injectable({ providedIn: 'root' })
export class Auth {
  private http = inject(HttpClient);
  private router = inject(Router);

  login(email: string, motDePasse: string): Observable<AuthResponse> {
    return this.http
      .post<AuthResponse>(`${environment.apiUrl}/auth/login`, { email, motDePasse })
      .pipe(
        tap(reponse => {
          // Le web est réservé au personnel : la session d'un CLIENT n'est pas gardée
          if (reponse.type === 'CLIENT') return;
          localStorage.setItem('token', reponse.token);
          localStorage.setItem('nom', reponse.nomComplet);
        })
      );
  }

  logout() {
    localStorage.removeItem('token');
    localStorage.removeItem('nom');
    this.router.navigate(['/connexion']);
  }

  get token(): string | null {
    return localStorage.getItem('token');
  }

  get nom(): string {
    return localStorage.getItem('nom') ?? '';
  }

  // Le rôle est lu dans le JWT ; null si pas de token, token illisible ou expiré.
  // Simple confort d'affichage : c'est le backend qui contrôle réellement les droits.
  get role(): Role | null {
    const token = this.token;
    if (!token) return null;
    try {
      const contenu = JSON.parse(atob(token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/')));
      return contenu.exp * 1000 > Date.now() ? contenu.role : null;
    } catch {
      return null;
    }
  }

  accueil(role: Role): string {
    return role === 'ADMIN' ? '/admin/dashboard' : '/agent/dashboard';
  }
}
