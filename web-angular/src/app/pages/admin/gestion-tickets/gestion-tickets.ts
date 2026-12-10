import { Component, computed, signal } from '@angular/core';

@Component({
  selector: 'app-gestion-tickets',
  imports: [],
  templateUrl: './gestion-tickets.html',
  styleUrl: './gestion-tickets.scss'
})
export class GestionTickets {
  statuts = ['Tous', 'En attente', 'En cours', 'Mis en attente', 'Terminé', 'Annulé'];

  tickets = signal([
    { id: 1, numero: 'A231', client: 'Amira Trabelsi', procedure: 'Carte grise', etape: 'Administration', heure: '09h12', statut: 'En cours' },
    { id: 2, numero: 'A232', client: 'Sami Gharbi', procedure: 'Carte grise', etape: 'Administration', heure: '09h20', statut: 'En attente' },
    { id: 3, numero: 'A233', client: 'Nour Ben Salah', procedure: 'Permis d\'exploitation', etape: 'Validation', heure: '09h26', statut: 'En attente' },
    { id: 4, numero: 'A229', client: 'Karim Jlassi', procedure: 'Carte grise', etape: 'Administration', heure: '08h58', statut: 'Mis en attente' },
    { id: 5, numero: 'A225', client: 'Ines Mansour', procedure: 'Carte grise', etape: 'Caisse', heure: '08h40', statut: 'Terminé' },
    { id: 6, numero: 'A226', client: 'Walid Hamdi', procedure: 'Carte grise', etape: 'Administration', heure: '08:45'.replace(':', 'h'), statut: 'Annulé' }
  ]);

  filtre = signal('Tous');

  liste = computed(() => {
    const f = this.filtre();
    return f === 'Tous' ? this.tickets() : this.tickets().filter(t => t.statut === f);
  });

  setFiltre(e: Event) { this.filtre.set((e.target as HTMLSelectElement).value); }

  peutAnnuler(statut: string) {
    return statut === 'En attente' || statut === 'En cours' || statut === 'Mis en attente';
  }

  annuler(id: number) {
    this.tickets.update(l => l.map(t => t.id === id ? { ...t, statut: 'Annulé' } : t));
  }
}
