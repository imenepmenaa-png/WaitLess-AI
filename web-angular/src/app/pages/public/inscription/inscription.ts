import { Component } from '@angular/core';
import { Router, RouterLink } from '@angular/router';

@Component({
  selector: 'app-inscription',
  imports: [RouterLink],
  templateUrl: './inscription.html',
  styleUrl: './inscription.scss'
})
export class Inscription {
  constructor(private router: Router) {}

  creerCompte() {
    // TEMPORAIRE : le backend créera toujours un compte avec le rôle CLIENT
    this.router.navigate(['/connexion']);
  }
}
