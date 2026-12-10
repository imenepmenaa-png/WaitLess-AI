import { Component, signal } from '@angular/core';

@Component({
  selector: 'app-gestion-services',
  imports: [],
  templateUrl: './gestion-services.html',
  styleUrl: './gestion-services.scss'
})
export class GestionServices {
  services = signal([
    { id: 1, nom: 'Administration', description: 'Dépôt et vérification du dossier', duree: 15, actif: true },
    { id: 2, nom: 'Validation', description: 'Validation technique du dossier', duree: 10, actif: true },
    { id: 3, nom: 'Caisse', description: 'Paiement des frais', duree: 10, actif: true }
  ]);
  prochainId = 4;
  message = signal('');

  ajouter(nom: HTMLInputElement, desc: HTMLInputElement, duree: HTMLInputElement) {
    if (!nom.value.trim()) {
      this.message.set('Le nom du service est obligatoire.');
      return;
    }
    const d = Math.max(1, +duree.value || 10);
    this.services.update(l => [...l, { id: this.prochainId++, nom: nom.value.trim(), description: desc.value.trim(), duree: d, actif: true }]);
    nom.value = ''; desc.value = ''; duree.value = '10';
    this.message.set('Service ajouté.');
  }

  basculer(id: number) {
    this.services.update(l => l.map(s => s.id === id ? { ...s, actif: !s.actif } : s));
  }

  supprimer(id: number) {
    this.services.update(l => l.filter(s => s.id !== id));
    this.message.set('Service supprimé.');
  }
}
