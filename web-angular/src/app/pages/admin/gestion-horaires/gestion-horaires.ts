import { Component, OnInit, inject, signal } from '@angular/core';
import { forkJoin } from 'rxjs';
import { Alertes } from '../../../components/alertes';
import { AdminApi, Horaire, Service } from '../../../services/admin-api';
import { EtatPage } from '../../../services/etat-page';

const JOURS = [
  { valeur: 'MONDAY', libelle: 'Lundi' }, { valeur: 'TUESDAY', libelle: 'Mardi' },
  { valeur: 'WEDNESDAY', libelle: 'Mercredi' }, { valeur: 'THURSDAY', libelle: 'Jeudi' },
  { valeur: 'FRIDAY', libelle: 'Vendredi' }, { valeur: 'SATURDAY', libelle: 'Samedi' },
  { valeur: 'SUNDAY', libelle: 'Dimanche' },
];

const VIDE = () => ({ id: null as number | null, serviceId: '', jour: 'MONDAY', heureDebut: '', heureFin: '' });

@Component({
  selector: 'app-gestion-horaires',
  imports: [Alertes],
  templateUrl: './gestion-horaires.html'
})
export class GestionHoraires implements OnInit {
  private api = inject(AdminApi);
  etat = new EtatPage();
  jours = JOURS;

  horaires = signal<Horaire[]>([]);
  services = signal<Service[]>([]);
  form = signal(VIDE());

  ngOnInit() {
    this.charger();
  }

  charger() {
    this.etat.charger(forkJoin([this.api.horaires(), this.api.services()]), ([horaires, services]) => {
      // Tri par service, puis jour de la semaine, puis heure
      const rang = (jour: string) => JOURS.findIndex(j => j.valeur === jour);
      this.horaires.set(horaires.sort((a, b) =>
        a.serviceId.localeCompare(b.serviceId) || rang(a.jour) - rang(b.jour) || a.heureDebut.localeCompare(b.heureDebut)));
      this.services.set(services);
    });
  }

  nomService(id: string) {
    return this.services().find(s => s.idService === id)?.nomService ?? id;
  }

  libelleJour(jour: string) {
    return JOURS.find(j => j.valeur === jour)?.libelle ?? jour;
  }

  modifier(h: Horaire) {
    this.form.set({ ...h, heureDebut: h.heureDebut.slice(0, 5), heureFin: h.heureFin.slice(0, 5) });
  }

  annuler() {
    this.form.set(VIDE());
  }

  enregistrer() {
    const { id, ...demande } = this.form();
    if (!demande.serviceId || !demande.heureDebut || !demande.heureFin) {
      this.etat.erreur.set('Choisissez le service, l\'heure de début et l\'heure de fin.');
      return;
    }
    const requete = id ? this.api.modifierHoraire(id, demande) : this.api.creerHoraire(demande);
    this.etat.envoyer(requete, id ? 'Horaire modifié.' : 'Horaire ajouté.', () => {
      this.annuler();
      this.charger();
    });
  }

  supprimer(h: Horaire) {
    if (!confirm(`Supprimer l'horaire du ${this.libelleJour(h.jour).toLowerCase()} ?`)) return;
    this.etat.envoyer(this.api.supprimerHoraire(h.id), 'Horaire supprimé.', () => this.charger());
  }
}
