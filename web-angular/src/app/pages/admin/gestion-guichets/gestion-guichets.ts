import { Component, signal } from '@angular/core';

@Component({
  selector: 'app-gestion-guichets',
  imports: [],
  templateUrl: './gestion-guichets.html',
  styleUrl: './gestion-guichets.scss'
})
export class GestionGuichets {
  services = ['Administration', 'Validation', 'Caisse'];

  guichets = signal([
    { id: 1, nom: 'Guichet 1', service: 'Administration', ouverture: '08h00', fermeture: '14h00', ouvert: true },
    { id: 2, nom: 'Guichet 2', service: 'Administration', ouverture: '08h00', fermeture: '14h00', ouvert: true },
    { id: 3, nom: 'Guichet 3', service: 'Validation', ouverture: '08h00', fermeture: '13h30', ouvert: true },
    { id: 4, nom: 'Guichet 4', service: 'Caisse', ouverture: '08h00', fermeture: '12h00', ouvert: false }
  ]);

  message = signal('');

  ajouter(nom: string, service: string, ouverture: string, fermeture: string) {
    if (!nom.trim()) {
      this.message.set('Le nom du guichet est obligatoire.');
      return;
    }
    this.guichets.update(l => [...l, {
      id: Date.now(), nom: nom.trim(), service,
      ouverture: ouverture || '08h00', fermeture: fermeture || '14h00', ouvert: true
    }]);
    this.message.set(`${nom.trim()} ajouté.`);
  }

  basculer(id: number) {
    this.guichets.update(l => l.map(g => g.id === id ? { ...g, ouvert: !g.ouvert } : g));
  }

  supprimer(id: number) {
    this.guichets.update(l => l.filter(g => g.id !== id));
  }
}
