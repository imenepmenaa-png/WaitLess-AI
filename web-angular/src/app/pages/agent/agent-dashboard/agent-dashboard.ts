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
    { value: '18', label: 'Tickets traités aujourd\'hui', color: '#00684B' },
    { value: '5', label: 'Tickets en attente', color: '#A5ADA8' },
    { value: '9 min', label: 'Durée moyenne de traitement', color: '#A5ADA8' },
    { value: '1', label: 'Ticket mis en attente', color: '#009B70' }
  ];

  prochains = [
    { numero: 'A232', procedure: 'Carte grise', attente: '34 min' },
    { numero: 'A233', procedure: 'Carte grise', attente: '28 min' },
    { numero: 'A234', procedure: 'Carte grise', attente: '23 min' }
  ];

  activites = [
    { texte: 'Ticket A230 terminé', temps: 'il y a 3 min', color: '#00684B' },
    { texte: 'Ticket A229 mis en attente', temps: 'il y a 12 min', color: '#009B70' },
    { texte: 'Ticket A228 transféré vers Validation', temps: 'il y a 20 min', color: '#A5ADA8' }
  ];
}
