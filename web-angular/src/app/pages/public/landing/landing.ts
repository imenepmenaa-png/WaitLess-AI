import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-landing',
  imports: [RouterLink],
  templateUrl: './landing.html',
  styleUrl: './landing.scss'
})
export class Landing {
  etapes = [
    { n: 1, titre: 'Choisir la procédure', texte: 'Description, étapes, documents à fournir et horaires de chaque guichet.' },
    { n: 2, titre: 'Ticket ou rendez-vous', texte: 'Un ticket virtuel pour aujourd\'hui, ou un créneau libre réservé à l\'avance.' },
    { n: 3, titre: 'Suivre la file', texte: 'Position, temps estimé recalculé en continu, notification quand votre tour approche.' },
    { n: 4, titre: 'Venir au bon moment', texte: 'SmartVisit AI vous dit si la visite est possible maintenant, ou quand revenir.' }
  ];

  horaires = [
    { nom: 'Administration', fermeture: '14h00', limitant: false },
    { nom: 'Validation', fermeture: '13h30', limitant: false },
    { nom: 'Caisse', fermeture: '12h00', limitant: true }
  ];
}
