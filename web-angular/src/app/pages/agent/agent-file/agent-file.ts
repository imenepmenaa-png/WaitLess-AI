import { Component } from '@angular/core';

@Component({
  selector: 'app-agent-file',
  imports: [],
  templateUrl: './agent-file.html',
  styleUrl: './agent-file.scss'
})
export class AgentFile {
  courant = { numero: 'A231', arrivee: '09h12', procedure: 'Carte grise', etape: '1 sur 3 · Administration' };

  file = [
    { numero: 'A232', procedure: 'Carte grise', arrivee: '09h20', attente: '34 min', statut: 'Prochain' },
    { numero: 'A233', procedure: 'Carte grise', arrivee: '09h26', attente: '28 min', statut: 'En attente' },
    { numero: 'A234', procedure: 'Carte grise', arrivee: '09h31', attente: '23 min', statut: 'En attente' },
    { numero: 'A235', procedure: 'Carte grise', arrivee: '09h40', attente: '14 min', statut: 'En attente' },
    { numero: 'A229', procedure: 'Carte grise', arrivee: '08h58', attente: '56 min', statut: 'Mis en attente' }
  ];

  appelerProchain() {
    if (this.file.length === 0) return;
    const [prochain, ...reste] = this.file;
    this.courant = { numero: prochain.numero, arrivee: prochain.arrivee, procedure: prochain.procedure, etape: '1 sur 3 · Administration' };
    this.file = reste.map((t, i) => (i === 0 ? { ...t, statut: 'Prochain' } : t));
  }
}
