import { DatePipe } from '@angular/common';
import { Component, inject } from '@angular/core';
import { Actualisation } from '../../../services/actualisation';
import { AgentApi, Transferts } from '../../../services/agent-api';

// Historique des transferts reçus et envoyés par le guichet
@Component({
  selector: 'app-historique',
  imports: [DatePipe],
  templateUrl: './historique.html',
})
export class Historique {
  private api = inject(AgentApi);
  transferts = new Actualisation<Transferts>(() => this.api.transferts());
}
