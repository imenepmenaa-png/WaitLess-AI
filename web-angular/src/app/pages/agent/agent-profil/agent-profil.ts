import { Component, inject, signal } from '@angular/core';
import { Alertes } from '../../../components/alertes';
import { AgentApi, Profil } from '../../../services/agent-api';
import { EtatPage } from '../../../services/etat-page';

// Profil de l'agent connecté (lecture seule : le compte est géré par l'administrateur)
@Component({
  selector: 'app-agent-profil',
  imports: [Alertes],
  templateUrl: './agent-profil.html',
})
export class AgentProfil {
  etat = new EtatPage();
  profil = signal<Profil | null>(null);

  constructor() {
    this.etat.charger(inject(AgentApi).profil(), profil => this.profil.set(profil));
  }
}
