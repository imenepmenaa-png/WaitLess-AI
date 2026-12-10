import { Component } from '@angular/core';

@Component({
  selector: 'app-admin-dashboard',
  imports: [],
  templateUrl: './admin-dashboard.html',
  styleUrl: './admin-dashboard.scss'
})
export class AdminDashboard {
  kpis = [
    { value: '1 248', label: 'Tickets aujourd\'hui', trend: '+12 %', up: true, color: '#1e3a8a' },
    { value: '24 min', label: 'Temps moyen d\'attente', trend: '−8 %', up: false, color: '#0d9488' },
    { value: '342', label: 'Rendez-vous aujourd\'hui', trend: '+18 %', up: true, color: '#7c3aed' },
    { value: '4 %', label: 'Non-présentations', trend: '−1 pt', up: false, color: '#16a34a' }
  ];

  affluence = [
    { h: '8h', v: 115 }, { h: '9h', v: 160 }, { h: '10h', v: 230 },
    { h: '11h', v: 275 }, { h: '12h', v: 265 }, { h: '13h', v: 245 }, { h: '14h', v: 165 }
  ];

  repartition = [
    { label: 'En attente', pct: 26, color: '#2563eb' },
    { label: 'En cours', pct: 10, color: '#f59e0b' },
    { label: 'Terminés', pct: 64, color: '#16a34a' }
  ];

  guichets = [
    { nom: 'Guichet 1', etat: 'Traitement en cours', ticket: 'A234', color: '#16a34a' },
    { nom: 'Guichet 2', etat: 'En attente (3 pers.)', ticket: 'A237', color: '#f59e0b' },
    { nom: 'Guichet 3', etat: 'Disponible', ticket: '—', color: '#16a34a' },
    { nom: 'Guichet 4', etat: 'En attente (1 pers.)', ticket: 'A241', color: '#f59e0b' }
  ];

  activites = [
    { texte: 'Ticket A237 appelé au Guichet 2', temps: 'il y a 2 min', color: '#16a34a' },
    { texte: 'Rendez-vous confirmé (14h30)', temps: 'il y a 5 min', color: '#2563eb' },
    { texte: 'Nouveau ticket A242', temps: 'il y a 7 min', color: '#2563eb' },
    { texte: 'Procédure mise à jour : Carte grise', temps: 'il y a 10 min', color: '#7c3aed' }
  ];

  get donut() {
    return `conic-gradient(#2563eb 0 26%, #f59e0b 26% 36%, #16a34a 36% 100%)`;
  }
}
