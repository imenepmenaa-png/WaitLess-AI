import { Component } from '@angular/core';

@Component({
  selector: 'app-admin-dashboard',
  imports: [],
  templateUrl: './admin-dashboard.html',
  styleUrl: './admin-dashboard.scss'
})
export class AdminDashboard {
  kpis = [
    { value: '1 248', label: 'Tickets aujourd\'hui', trend: '+12 %', up: true, color: '#00684B' },
    { value: '24 min', label: 'Temps moyen d\'attente', trend: '−8 %', up: false, color: '#009B70' },
    { value: '342', label: 'Rendez-vous aujourd\'hui', trend: '+18 %', up: true, color: '#A5ADA8' },
    { value: '4 %', label: 'Non-présentations', trend: '−1 pt', up: false, color: '#00684B' }
  ];

  affluence = [
    { h: '8h', v: 115 }, { h: '9h', v: 160 }, { h: '10h', v: 230 },
    { h: '11h', v: 275 }, { h: '12h', v: 265 }, { h: '13h', v: 245 }, { h: '14h', v: 165 }
  ];

  repartition = [
    { label: 'En attente', pct: 26, color: '#A5ADA8' },
    { label: 'En cours', pct: 10, color: '#009B70' },
    { label: 'Terminés', pct: 64, color: '#00684B' }
  ];

  guichets = [
    { nom: 'Guichet 1', etat: 'Traitement en cours', ticket: 'A234', color: '#00684B' },
    { nom: 'Guichet 2', etat: 'En attente (3 pers.)', ticket: 'A237', color: '#009B70' },
    { nom: 'Guichet 3', etat: 'Disponible', ticket: '—', color: '#00684B' },
    { nom: 'Guichet 4', etat: 'En attente (1 pers.)', ticket: 'A241', color: '#009B70' }
  ];

  activites = [
    { texte: 'Ticket A237 appelé au Guichet 2', temps: 'il y a 2 min', color: '#00684B' },
    { texte: 'Rendez-vous confirmé (14h30)', temps: 'il y a 5 min', color: '#A5ADA8' },
    { texte: 'Nouveau ticket A242', temps: 'il y a 7 min', color: '#A5ADA8' },
    { texte: 'Procédure mise à jour : Carte grise', temps: 'il y a 10 min', color: '#A5ADA8' }
  ];

  get donut() {
    return `conic-gradient(#A5ADA8 0 26%, #009B70 26% 36%, #00684B 36% 100%)`;
  }
}
