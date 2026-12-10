import { Component } from '@angular/core';
import { Router, RouterLink } from '@angular/router';

@Component({
  selector: 'app-connexion',
  imports: [RouterLink],
  templateUrl: './connexion.html',
  styleUrl: './connexion.scss'
})
export class Connexion {
  constructor(private router: Router) {}

  seConnecter(email: string) {
    // TEMPORAIRE : en vrai, le rôle viendra du JWT (backend)
    if (email.includes('admin')) this.router.navigate(['/admin/dashboard']);
    else if (email.includes('agent')) this.router.navigate(['/agent/dashboard']);
    else this.router.navigate(['/client/dashboard']);
  }
}
