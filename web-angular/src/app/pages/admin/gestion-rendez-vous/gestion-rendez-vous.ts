import { Component, computed, signal } from '@angular/core';

@Component({
  selector: 'app-gestion-rendez-vous',
  imports: [],
  templateUrl: './gestion-rendez-vous.html',
  styleUrl: './gestion-rendez-vous.scss'
})
export class GestionRendezVous {
  statuts = ['Tous', 'Confirmé', 'Terminé', 'Annulé', 'Absent'];

  rdvs = signal([
    { id: 1, client: 'Amira Trabelsi', procedure: 'Carte grise', date: '23/11/2026', heure: '09h30', statut: 'Confirmé' },
    { id: 2, client: 'Sami Gharbi', procedure: 'Carte grise', date: '23/11/2026', heure: '10h00', statut: 'Confirmé' },
    { id: 3, client: 'Nour Ben Salah', procedure: 'Permis d\'exploitation', date: '17/11/2026', heure: '08h30', statut: 'Terminé' },
    { id: 4, client: 'Karim Jlassi', procedure: 'Carte grise', date: '16/11/2026', heure: '11h00', statut: 'Absent' },
    { id: 5, client: 'Ines Mansour', procedure: 'Carte grise', date: '16/11/2026', heure: '09h00', statut: 'Annulé' }
  ]);

  filtre = signal('Tous');

  filtres = computed(() => {
    const f = this.filtre();
    return f === 'Tous' ? this.rdvs() : this.rdvs().filter(r => r.statut === f);
  });

  setFiltre(e: Event) { this.filtre.set((e.target as HTMLSelectElement).value); }

  annuler(id: number) {
    this.rdvs.update(l => l.map(r => r.id === id ? { ...r, statut: 'Annulé' } : r));
  }
}
