import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-agent-dashboard',
  imports: [RouterLink],
  templateUrl: './agent-dashboard.html',
  styleUrl: './agent-dashboard.scss'
})
export class AgentDashboard {
  kpis = [
    { value: '18', label: 'Tickets traités aujourd\'hui', color: '#16a34a' },
    { value: '5', label: 'Tickets en attente', color: '#2563eb' },
    { value: '9 min', label: 'Durée moyenne de traitement', color: '#7c3aed' },
    { value: '1', label: 'Ticket mis en attente', color: '#f59e0b' }
  ];

  prochains = [
    { numero: 'A232', procedure: 'Carte grise', attente: '34 min' },
    { numero: 'A233', procedure: 'Carte grise', attente: '28 min' },
    { numero: 'A234', procedure: 'Carte grise', attente: '23 min' }
  ];

  activites = [
    { texte: 'Ticket A230 terminé', temps: 'il y a 3 min', color: '#16a34a' },
    { texte: 'Ticket A229 mis en attente', temps: 'il y a 12 min', color: '#f59e0b' },
    { texte: 'Ticket A228 transféré vers Validation', temps: 'il y a 20 min', color: '#2563eb' }
  ];
}
