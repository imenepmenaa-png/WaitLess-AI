import { Component } from '@angular/core';

@Component({
  selector: 'app-voicedoc',
  imports: [],
  templateUrl: './voicedoc.html',
  styleUrl: './voicedoc.scss'
})
export class Voicedoc {
  idees = [
    'Poser une question vocale sur les documents à fournir',
    'Obtenir la liste des pièces d\'une procédure',
    'Réponses en français et en arabe'
  ];
}
