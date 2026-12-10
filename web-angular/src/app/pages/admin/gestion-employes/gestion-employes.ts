import { Component, signal } from '@angular/core';

@Component({
  selector: 'app-gestion-employes',
  imports: [],
  templateUrl: './gestion-employes.html',
  styleUrl: './gestion-employes.scss'
})
export class GestionEmployes {
  guichets = ['Guichet 1', 'Guichet 2', 'Guichet 3', 'Guichet 4'];

  employes = signal([
    { id: 1, nom: 'Agent A', email: 'agent@gmail.com', guichet: 'Guichet 2', actif: true },
    { id: 2, nom: 'Agent B', email: 'agentb@gmail.com', guichet: 'Guichet 3', actif: true },
    { id: 3, nom: 'Agent C', email: 'agentc@gmail.com', guichet: 'Guichet 4', actif: false }
  ]);

  message = signal('');

  ajouter(nom: string, email: string, guichet: string) {
    if (!nom.trim() || !email.trim()) {
      this.message.set('Le nom et l\'email sont obligatoires.');
      return;
    }
    this.employes.update(l => [...l, { id: Date.now(), nom: nom.trim(), email: email.trim(), guichet, actif: true }]);
    this.message.set(`Employé ${nom.trim()} ajouté.`);
  }

  basculer(id: number) {
    this.employes.update(l => l.map(e => e.id === id ? { ...e, actif: !e.actif } : e));
  }

  supprimer(id: number) {
    this.employes.update(l => l.filter(e => e.id !== id));
  }
}
