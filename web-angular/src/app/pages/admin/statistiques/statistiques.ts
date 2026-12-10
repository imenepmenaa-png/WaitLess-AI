import { Component } from '@angular/core';

@Component({
  selector: 'app-statistiques',
  imports: [],
  templateUrl: './statistiques.html',
  styleUrl: './statistiques.scss'
})
export class Statistiques {
  kpis = [
    { value: '1 248', label: 'Tickets aujourd\'hui', color: '#1e3a8a' },
    { value: '24 min', label: 'Attente moyenne', color: '#0d9488' },
    { value: '4 %', label: 'Taux de non-présentation', color: '#f59e0b' },
    { value: '87 %', label: 'Visites SmartVisit « possible »', color: '#16a34a' }
  ];

  semaine = [
    { jour: 'Lun', v: 1180 }, { jour: 'Mar', v: 1248 }, { jour: 'Mer', v: 1090 },
    { jour: 'Jeu', v: 1320 }, { jour: 'Ven', v: 980 }
  ];

  max = Math.max(...this.semaine.map(s => s.v));

  prevision = [
    { h: '9h', niveau: 'Moyenne', pct: 55 },
    { h: '10h', niveau: 'Forte', pct: 85 },
    { h: '11h', niveau: 'Très forte', pct: 100 },
    { h: '12h', niveau: 'Forte', pct: 90 },
    { h: '13h', niveau: 'Moyenne', pct: 60 }
  ];

  recommandations = [
    'Ouvrir un guichet supplémentaire entre 10h et 12h.',
    'La Caisse ferme à 12h : c\'est le guichet limitant pour la plupart des démarches.',
    'Envoyer un rappel aux clients ayant un rendez-vous, pour réduire les non-présentations.'
  ];
}
