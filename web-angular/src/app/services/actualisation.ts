import { HttpErrorResponse } from '@angular/common/http';
import { DestroyRef, inject, signal } from '@angular/core';
import { Observable } from 'rxjs';
import { INTERVALLE_POLLING } from './agent-api';
import { messageErreur } from './etat-page';

// Recharge les données d'une page tout de suite puis à intervalle régulier.
// À créer dans un champ du composant : le minuteur s'arrête quand on quitte la page.
export class Actualisation<T> {
  donnees = signal<T | null>(null);
  erreur = signal('');

  constructor(private requete: () => Observable<T>, private suite: (donnees: T) => void = () => {}) {
    const minuteur = setInterval(() => this.rafraichir(), INTERVALLE_POLLING);
    inject(DestroyRef).onDestroy(() => clearInterval(minuteur));
    this.rafraichir();
  }

  rafraichir() {
    this.requete().subscribe({
      next: donnees => {
        this.suite(donnees);
        this.donnees.set(donnees);
        this.erreur.set('');
      },
      // Les dernières données restent affichées, avec le message d'erreur
      error: (erreur: HttpErrorResponse) => this.erreur.set(messageErreur(erreur)),
    });
  }
}
