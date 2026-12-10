import { Component, signal } from '@angular/core';

@Component({
  selector: 'app-rendez-vous',
  imports: [],
  templateUrl: './rendez-vous.html',
  styleUrl: './rendez-vous.scss'
})
export class RendezVous {
  procedures = ['Carte grise', 'Permis d\'exploitation'];
  creneaux = ['08h30', '09h30', '10h30', '11h00'];

  rdvs = signal([
    { id: 1, procedure: 'Carte grise', date: '23/11/2026', heure: '09h30', statut: 'Confirmé' },
    { id: 2, procedure: 'Carte grise', date: '05/11/2026', heure: '10h00', statut: 'Terminé' }
  ]);

  procedure = signal('Carte grise');
  date = signal('');
  heure = signal('');
  message = signal('');

  setProcedure(e: Event) { this.procedure.set((e.target as HTMLSelectElement).value); }
  setDate(e: Event) { this.date.set((e.target as HTMLInputElement).value); }
  choisirHeure(h: string) { this.heure.set(h); }

  reserver() {
    if (!this.date() || !this.heure()) {
      this.message.set('Choisissez une date et un créneau.');
      return;
    }
    const [a, m, j] = this.date().split('-');
    this.rdvs.update(l => [
      { id: Date.now(), procedure: this.procedure(), date: `${j}/${m}/${a}`, heure: this.heure(), statut: 'Confirmé' },
      ...l
    ]);
    this.message.set('Rendez-vous réservé !');
    this.date.set('');
    this.heure.set('');
  }

  annuler(id: number) {
    this.rdvs.update(l => l.map(r => r.id === id ? { ...r, statut: 'Annulé' } : r));
  }
}
