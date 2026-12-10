import { Component, signal } from '@angular/core';

@Component({
  selector: 'app-gestion-procedures',
  imports: [],
  templateUrl: './gestion-procedures.html',
  styleUrl: './gestion-procedures.scss'
})
export class GestionProcedures {
  procedures = signal([
    { id: 1, nom: 'Carte grise', etapes: ['Administration', 'Validation', 'Caisse'], documents: 'CIN, ancienne carte grise, justificatif' },
    { id: 2, nom: 'Permis d\'exploitation', etapes: ['Administration', 'Validation', 'Caisse'], documents: 'CIN, dossier technique' }
  ]);

  message = signal('');

  ajouter(nom: string, etapes: string, documents: string) {
    const liste = etapes.split(',').map(e => e.trim()).filter(e => e);
    if (!nom.trim() || liste.length === 0) {
      this.message.set('Le nom et au moins une étape sont obligatoires.');
      return;
    }
    this.procedures.update(l => [...l, { id: Date.now(), nom: nom.trim(), etapes: liste, documents: documents.trim() }]);
    this.message.set(`Procédure ${nom.trim()} ajoutée.`);
  }

  supprimer(id: number) {
    this.procedures.update(l => l.filter(p => p.id !== id));
  }
}
