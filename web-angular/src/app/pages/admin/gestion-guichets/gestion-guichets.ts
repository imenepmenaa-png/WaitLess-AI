import { Component, OnInit, inject, signal } from '@angular/core';
import { forkJoin } from 'rxjs';
import { Alertes } from '../../../components/alertes';
import { AdminApi, Agent, Guichet, Organisation, Service, StatutGuichet } from '../../../services/admin-api';
import { EtatPage } from '../../../services/etat-page';

const VIDE = () => ({
  id: null as number | null, numero: '', organisationId: null as number | null,
  statut: 'CLOSED' as StatutGuichet, serviceIds: [] as string[],
});

@Component({
  selector: 'app-gestion-guichets',
  imports: [Alertes],
  templateUrl: './gestion-guichets.html'
})
export class GestionGuichets implements OnInit {
  private api = inject(AdminApi);
  etat = new EtatPage();

  guichets = signal<Guichet[]>([]);
  agents = signal<Agent[]>([]);
  services = signal<Service[]>([]);
  organisations = signal<Organisation[]>([]);
  form = signal(VIDE());

  statuts: { valeur: StatutGuichet; libelle: string }[] = [
    { valeur: 'OPEN', libelle: 'Ouvert' },
    { valeur: 'PAUSED', libelle: 'En pause' },
    { valeur: 'CLOSED', libelle: 'Fermé' },
  ];

  ngOnInit() {
    this.charger();
  }

  charger() {
    const tout = forkJoin({
      guichets: this.api.guichets(), agents: this.api.agents(),
      services: this.api.services(), organisations: this.api.organisations(),
    });
    this.etat.charger(tout, donnees => {
      this.guichets.set(donnees.guichets);
      this.agents.set(donnees.agents);
      this.services.set(donnees.services);
      this.organisations.set(donnees.organisations);
      // Une seule organisation : on la choisit d'office
      if (donnees.organisations.length === 1) this.form().organisationId ??= donnees.organisations[0].idOrganisation;
    });
  }

  libelleStatut(statut: StatutGuichet) {
    return this.statuts.find(s => s.valeur === statut)?.libelle ?? statut;
  }

  nomService(id: string) {
    return this.services().find(s => s.idService === id)?.nomService ?? id;
  }

  cocher(id: string) {
    const ids = this.form().serviceIds;
    this.form().serviceIds = ids.includes(id) ? ids.filter(i => i !== id) : [...ids, id];
  }

  modifier(g: Guichet) {
    this.form.set({
      id: g.idGuichet, numero: g.numero, organisationId: g.organisationId,
      statut: g.statut, serviceIds: [...g.serviceIds],
    });
  }

  annuler() {
    this.form.set(VIDE());
  }

  creerOrganisation(nom: string) {
    if (!nom.trim()) return;
    this.etat.envoyer(this.api.creerOrganisation(nom.trim()), 'Organisation ajoutée.', () => this.charger());
  }

  enregistrer() {
    const { id, numero, organisationId, statut, serviceIds } = this.form();
    if (!numero.trim() || !organisationId) {
      this.etat.erreur.set("Le numéro et l'organisation sont obligatoires.");
      return;
    }
    const demande = { numero: numero.trim(), organisationId, statut, serviceIds };
    const requete = id ? this.api.modifierGuichet(id, demande) : this.api.creerGuichet(demande);
    this.etat.envoyer(requete, id ? 'Guichet modifié.' : 'Guichet ajouté.', () => {
      this.annuler();
      this.charger();
    });
  }

  basculer(g: Guichet) {
    if (g.actif && !confirm(`Désactiver le guichet ${g.numero} ? Son agent sera libéré.`)) return;
    const requete = g.actif ? this.api.desactiverGuichet(g.idGuichet)
      : this.api.modifierGuichet(g.idGuichet, { numero: g.numero, organisationId: g.organisationId, actif: true });
    this.etat.envoyer(requete, g.actif ? 'Guichet désactivé.' : 'Guichet réactivé.', () => this.charger());
  }

  affecter(g: Guichet, choix: HTMLSelectElement) {
    const agentId = +choix.value;
    const requete = agentId ? this.api.affecterAgent(g.idGuichet, agentId) : this.api.retirerAgent(g.idGuichet);
    // En cas de refus, la liste doit revenir à l'agent actuel
    choix.value = String(g.agent?.id ?? '');
    this.etat.envoyer(requete, agentId ? 'Agent affecté.' : 'Agent retiré.', () => this.charger());
  }
}
