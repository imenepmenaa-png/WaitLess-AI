import { Component, OnInit, inject, signal } from '@angular/core';
import { Alertes } from '../../../components/alertes';
import { AdminApi, Statistiques as Donnees } from '../../../services/admin-api';
import { EtatPage } from '../../../services/etat-page';

@Component({
  selector: 'app-statistiques',
  imports: [Alertes],
  templateUrl: './statistiques.html'
})
export class Statistiques implements OnInit {
  private api = inject(AdminApi);
  etat = new EtatPage();
  stats = signal<Donnees | null>(null);

  ngOnInit() {
    this.actualiser();
  }

  actualiser() {
    this.etat.erreur.set('');
    this.etat.charger(this.api.statistiques(), donnees => this.stats.set(donnees));
  }

  // null = aucune donnée : on ne l'affiche pas comme un zéro
  minutes(valeur: number | null) {
    return valeur === null ? '—' : `${valeur} min`;
  }

  hauteur(tickets: number) {
    const max = Math.max(...this.stats()!.affluenceParHeure.map(h => h.tickets));
    return (tickets / max) * 150;
  }
}
