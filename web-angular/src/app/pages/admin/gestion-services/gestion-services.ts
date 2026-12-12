import { Component, OnInit, inject, signal } from '@angular/core';
import { forkJoin } from 'rxjs';
import { Alertes } from '../../../components/alertes';
import { AdminApi, Organisation, Service } from '../../../services/admin-api';
import { EtatPage } from '../../../services/etat-page';

const VIDE = () => ({
  idService: '', nomService: '', description: '', dureeMoyenneMinutes: null as number | null,
  priorite: null as number | null, organisationId: null as number | null,
});

@Component({
  selector: 'app-gestion-services',
  imports: [Alertes],
  templateUrl: './gestion-services.html'
})
export class GestionServices implements OnInit {
  private api = inject(AdminApi);
  etat = new EtatPage();

  services = signal<Service[]>([]);
  organisations = signal<Organisation[]>([]);
  // idService vide = création, sinon modification
  form = signal(VIDE());

  ngOnInit() {
    this.charger();
  }

  charger() {
    // forkJoin : attend les deux réponses
    this.etat.charger(forkJoin([this.api.services(), this.api.organisations()]), ([services, organisations]) => {
      this.services.set(services);
      this.organisations.set(organisations);
    });
  }

  modifier(s: Service) {
    this.form.set({ ...s, description: s.description ?? '' });
  }

  annuler() {
    this.form.set(VIDE());
  }

  enregistrer() {
    const { idService, ...champs } = this.form();
    if (!champs.nomService.trim()) {
      this.etat.erreur.set('Le nom du service est obligatoire.');
      return;
    }
    const requete = idService ? this.api.modifierService(idService, champs) : this.api.creerService(champs);
    this.etat.envoyer(requete, idService ? 'Service modifié.' : 'Service ajouté.', () => {
      this.annuler();
      this.charger();
    });
  }

  basculer(s: Service) {
    if (s.actif && !confirm(`Désactiver le service « ${s.nomService} » ?`)) return;
    const requete = s.actif ? this.api.desactiverService(s.idService)
      : this.api.modifierService(s.idService, { ...s, actif: true });
    this.etat.envoyer(requete, s.actif ? 'Service désactivé.' : 'Service réactivé.', () => this.charger());
  }
}
