import { Component, signal } from '@angular/core';

@Component({
  selector: 'app-mon-guichet',
  imports: [],
  templateUrl: './mon-guichet.html',
  styleUrl: './mon-guichet.scss'
})
export class MonGuichet {
  guichet = {
    nom: 'Guichet 2',
    service: 'Administration',
    ouverture: '08h00',
    fermeture: '14h00',
    procedures: ['Carte grise', 'Permis d\'exploitation']
  };

  ouvert = signal(true);

  basculer() { this.ouvert.update(v => !v); }
}
