import { Component, signal } from '@angular/core';

@Component({
  selector: 'app-parametres',
  imports: [],
  templateUrl: './parametres.html',
  styleUrl: './parametres.scss'
})
export class Parametres {
  minParPersonne = signal(4);
  seuilRisque = signal(30);
  notifTour = signal(true);
  notifRdv = signal(true);
  message = signal('');

  setMin(e: Event) { this.minParPersonne.set(+(e.target as HTMLInputElement).value); }
  setSeuil(e: Event) { this.seuilRisque.set(+(e.target as HTMLInputElement).value); }
  toggleTour() { this.notifTour.update(v => !v); }
  toggleRdv() { this.notifRdv.update(v => !v); }

  enregistrer() {
    // TEMPORAIRE : plus tard on enverra les paramètres au backend
    this.message.set('Paramètres enregistrés.');
  }
}
