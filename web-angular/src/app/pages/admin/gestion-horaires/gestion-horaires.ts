import { Component, computed, signal } from '@angular/core';

@Component({
  selector: 'app-gestion-horaires',
  imports: [],
  templateUrl: './gestion-horaires.html',
  styleUrl: './gestion-horaires.scss'
})
export class GestionHoraires {
  guichets = signal([
    { id: 1, nom: 'Guichet 1', service: 'Administration', ouverture: '08:00', fermeture: '14:00', ouvert: true },
    { id: 2, nom: 'Guichet 2', service: 'Administration', ouverture: '08:00', fermeture: '14:00', ouvert: true },
    { id: 3, nom: 'Guichet 3', service: 'Validation', ouverture: '08:00', fermeture: '13:30', ouvert: true },
    { id: 4, nom: 'Guichet 4', service: 'Caisse', ouverture: '08:00', fermeture: '12:00', ouvert: true }
  ]);
  message = signal('');

  // Le guichet qui ferme en premier décide si la visite est possible (SmartVisit AI)
  limitant = computed(() => {
    const ouverts = this.guichets().filter(g => g.ouvert);
    return ouverts.length ? ouverts.reduce((a, b) => (b.fermeture < a.fermeture ? b : a)) : null;
  });

  setHeure(id: number, champ: 'ouverture' | 'fermeture', e: Event) {
    const valeur = (e.target as HTMLInputElement).value;
    this.guichets.update(l => l.map(g => g.id === id ? { ...g, [champ]: valeur } : g));
    this.message.set('');
  }

  enregistrer() {
    // TEMPORAIRE : plus tard on enverra les horaires au backend
    this.message.set('Horaires enregistrés.');
  }
}
