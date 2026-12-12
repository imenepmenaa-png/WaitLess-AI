import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { Auth } from '../../../services/auth';

@Component({
  selector: 'app-connexion',
  imports: [RouterLink],
  templateUrl: './connexion.html',
  styleUrl: './connexion.scss'
})
export class Connexion {
  private auth = inject(Auth);
  private router = inject(Router);

  // signal : l'affichage se met à jour quand la valeur change
  erreur = signal('');
  enCours = signal(false);

  seConnecter(email: string, motDePasse: string) {
    if (!email || !motDePasse) {
      this.erreur.set('Saisissez votre email et votre mot de passe.');
      return;
    }
    this.erreur.set('');
    this.enCours.set(true);

    this.auth.login(email, motDePasse).subscribe({
      next: reponse => {
        this.enCours.set(false);
        if (reponse.type === 'CLIENT') {
          this.erreur.set("Cet espace est réservé aux agents et administrateurs. Les clients utilisent l'application mobile.");
          return;
        }
        this.router.navigate([this.auth.accueil(reponse.type)]);
      },
      error: (erreur: HttpErrorResponse) => {
        this.enCours.set(false);
        if (erreur.status === 401) this.erreur.set('Email ou mot de passe incorrect.');
        else if (erreur.status === 0) this.erreur.set('Serveur injoignable. Vérifiez que le backend est démarré.');
        else this.erreur.set('La connexion a échoué. Réessayez.');
      }
    });
  }
}
