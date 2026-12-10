import { Injectable } from '@angular/core';
import { Router } from '@angular/router';

export type Role = 'CLIENT' | 'AGENT' | 'ADMIN';

@Injectable({ providedIn: 'root' })
export class Auth {
  constructor(private router: Router) {}

  // TEMPORAIRE : plus tard le rôle viendra du JWT (backend)
  login(role: Role) {
    try { localStorage.setItem('role', role); } catch {}
  }

  logout() {
    try { localStorage.removeItem('role'); } catch {}
    this.router.navigate(['/connexion']);
  }

  get role(): Role | null {
    try { return localStorage.getItem('role') as Role | null; } catch { return null; }
  }

  accueil(role: Role): string {
    if (role === 'ADMIN') return '/admin/dashboard';
    if (role === 'AGENT') return '/agent/dashboard';
    return '/client/dashboard';
  }
}
