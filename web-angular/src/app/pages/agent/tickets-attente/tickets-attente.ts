import { Component, signal } from '@angular/core';

@Component({
  selector: 'app-tickets-attente',
  imports: [],
  templateUrl: './tickets-attente.html',
  styleUrl: './tickets-attente.scss'
})
export class TicketsAttente {
  tickets = signal([
    { numero: 'A229', procedure: 'Carte grise', arrivee: '08h58', attente: '56 min', statut: 'Mis en attente' },
    { numero: 'A232', procedure: 'Carte grise', arrivee: '09h20', attente: '34 min', statut: 'Prochain' },
    { numero: 'A233', procedure: 'Carte grise', arrivee: '09h26', attente: '28 min', statut: 'En attente' },
    { numero: 'A234', procedure: 'Carte grise', arrivee: '09h31', attente: '23 min', statut: 'En attente' },
    { numero: 'A235', procedure: 'Permis d\'exploitation', arrivee: '09h40', attente: '14 min', statut: 'En attente' }
  ]);

  message = signal('');

  reprendre(numero: string) {
    this.tickets.update(l => l.map(t => t.numero === numero ? { ...t, statut: 'Prochain' } : t));
    this.message.set(`Ticket ${numero} remis dans la file.`);
  }
}
