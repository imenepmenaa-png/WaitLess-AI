import { Component, computed, signal } from '@angular/core';

@Component({
  selector: 'app-historique',
  imports: [],
  templateUrl: './historique.html',
  styleUrl: './historique.scss'
})
export class Historique {
  traites = [
    { numero: 'A230', procedure: 'Carte grise', heure: '10h05', duree: '8 min', resultat: 'Terminé' },
    { numero: 'A228', procedure: 'Carte grise', heure: '09h52', duree: '11 min', resultat: 'Transféré' },
    { numero: 'A227', procedure: 'Permis d\'exploitation', heure: '09h38', duree: '9 min', resultat: 'Terminé' },
    { numero: 'A225', procedure: 'Carte grise', heure: '09h20', duree: '7 min', resultat: 'Terminé' },
    { numero: 'A224', procedure: 'Carte grise', heure: '09h05', duree: '12 min', resultat: 'Absent' }
  ];

  recherche = signal('');

  filtres = computed(() => {
    const r = this.recherche().trim().toLowerCase();
    return this.traites.filter(t => t.numero.toLowerCase().includes(r) || t.procedure.toLowerCase().includes(r));
  });

  setRecherche(e: Event) { this.recherche.set((e.target as HTMLInputElement).value); }
}
