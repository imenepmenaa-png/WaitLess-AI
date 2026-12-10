import { Component, signal } from '@angular/core';

@Component({
  selector: 'app-prendre-ticket',
  imports: [],
  templateUrl: './prendre-ticket.html',
  styleUrl: './prendre-ticket.scss'
})
export class PrendreTicket {
  procedures = [
    { nom: 'Carte grise', etapes: ['Administration', 'Validation', 'Caisse'] },
    { nom: 'Permis d\'exploitation', etapes: ['Administration', 'Validation', 'Caisse'] }
  ];
  choisie = signal<string | null>(null);
  ticket = signal<string | null>(null);

  choisir(nom: string) { this.choisie.set(nom); this.ticket.set(null); }
  confirmer() { this.ticket.set('A' + (238 + Math.floor(Math.random() * 20))); }
}
