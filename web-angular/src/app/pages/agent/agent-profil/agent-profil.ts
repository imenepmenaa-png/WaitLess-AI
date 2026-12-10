import { Component, signal } from '@angular/core';

@Component({
  selector: 'app-agent-profil',
  imports: [],
  templateUrl: './agent-profil.html',
  styleUrl: './agent-profil.scss'
})
export class AgentProfil {
  nom = signal('Agent A');
  email = signal('agent@gmail.com');
  telephone = signal('+216 21 000 000');
  message = signal('');

  setNom(e: Event) { this.nom.set((e.target as HTMLInputElement).value); }
  setEmail(e: Event) { this.email.set((e.target as HTMLInputElement).value); }
  setTelephone(e: Event) { this.telephone.set((e.target as HTMLInputElement).value); }

  enregistrer() {
    // TEMPORAIRE : plus tard on enverra les données au backend
    this.message.set('Profil enregistré.');
  }
}
