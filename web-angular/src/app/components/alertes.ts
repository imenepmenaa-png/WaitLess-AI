import { Component, input } from '@angular/core';
import { EtatPage } from '../services/etat-page';

// Affiche le chargement, l'erreur ou la confirmation d'une page
@Component({
  selector: 'app-alertes',
  template: `
    @if (etat().chargement()) { <p class="vide" role="status">Chargement…</p> }
    @if (etat().erreur()) { <p class="alerte erreur-api" role="alert">{{ etat().erreur() }}</p> }
    @if (etat().message()) { <p class="alerte ok" role="status">{{ etat().message() }}</p> }
  `,
})
export class Alertes {
  etat = input.required<EtatPage>();
}
