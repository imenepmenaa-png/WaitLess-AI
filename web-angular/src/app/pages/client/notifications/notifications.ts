import { Component, signal } from '@angular/core';

@Component({
  selector: 'app-notifications',
  imports: [],
  templateUrl: './notifications.html',
  styleUrl: './notifications.scss'
})
export class Notifications {
  liste = signal([
    { id: 1, titre: 'Votre tour approche.', detail: 'Il reste 3 personnes devant vous · 10h02', lu: false },
    { id: 2, titre: 'Ticket A237 créé.', detail: 'Carte grise · 09h48', lu: false },
    { id: 3, titre: 'Rendez-vous confirmé.', detail: 'Lun. 23 nov. · 09h30', lu: true }
  ]);

  marquerLu(id: number) {
    this.liste.update(l => l.map(n => n.id === id ? { ...n, lu: true } : n));
  }

  toutLire() {
    this.liste.update(l => l.map(n => ({ ...n, lu: true })));
  }
}
