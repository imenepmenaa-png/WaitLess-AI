import { Component } from '@angular/core';

@Component({
  selector: 'app-client-dashboard',
  imports: [],
  templateUrl: './client-dashboard.html',
  styleUrl: './client-dashboard.scss'
})
export class ClientDashboard {
  steps = [
    { nom: '1. Administration', info: 'En attente · jusqu\'à 14h00', actif: true },
    { nom: '2. Validation', info: 'À venir · jusqu\'à 13h30', actif: false },
    { nom: '3. Caisse', info: 'À venir · jusqu\'à 12h00', actif: false }
  ];

  guichets = [
    { nom: 'Guichet 2 · Administration', etat: 'Ouvert', ok: true },
    { nom: 'Guichet 3 · Validation', etat: 'Ouvert', ok: true },
    { nom: 'Guichet 4 · Caisse', etat: 'Ferme à 12h00', ok: false }
  ];

  notifications = [
    { titre: 'Votre tour approche.', detail: 'Il reste 3 personnes devant vous · 10h02' },
    { titre: 'Ticket A237 créé.', detail: 'Carte grise · 09h48' }
  ];
}
