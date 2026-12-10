import { Component, signal } from '@angular/core';

@Component({
  selector: 'app-mes-tickets',
  imports: [],
  templateUrl: './mes-tickets.html',
  styleUrl: './mes-tickets.scss'
})
export class MesTickets {
  tickets = signal([
    { numero: 'A237', procedure: 'Carte grise', date: '16/11/2026', statut: 'En attente' },
    { numero: 'A198', procedure: 'Carte grise', date: '02/11/2026', statut: 'Terminé' },
    { numero: 'A145', procedure: 'Permis d\'exploitation', date: '20/10/2026', statut: 'Annulé' }
  ]);

  annuler(numero: string) {
    this.tickets.update(l => l.map(t => t.numero === numero ? { ...t, statut: 'Annulé' } : t));
  }
}
