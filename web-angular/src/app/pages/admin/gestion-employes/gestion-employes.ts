import { Component, OnInit, inject, signal } from '@angular/core';
import { forkJoin } from 'rxjs';
import { Alertes } from '../../../components/alertes';
import { AdminApi, Agent, Guichet } from '../../../services/admin-api';
import { EtatPage } from '../../../services/etat-page';

const VIDE = () => ({ id: null as number | null, nomComplet: '', email: '', matricule: '', motDePasse: '' });

@Component({
  selector: 'app-gestion-employes',
  imports: [Alertes],
  templateUrl: './gestion-employes.html'
})
export class GestionEmployes implements OnInit {
  private api = inject(AdminApi);
  etat = new EtatPage();

  agents = signal<Agent[]>([]);
  guichets = signal<Guichet[]>([]);
  form = signal(VIDE());

  ngOnInit() {
    this.charger();
  }

  charger() {
    this.etat.charger(forkJoin([this.api.agents(), this.api.guichets()]), ([agents, guichets]) => {
      this.agents.set(agents);
      this.guichets.set(guichets);
    });
  }

  numeroGuichet(id: number | null) {
    return this.guichets().find(g => g.idGuichet === id)?.numero ?? '—';
  }

  modifier(a: Agent) {
    this.form.set({ id: a.id, nomComplet: a.nomComplet, email: a.email, matricule: a.matricule ?? '', motDePasse: '' });
  }

  annuler() {
    this.form.set(VIDE());
  }

  enregistrer() {
    const { id, motDePasse, ...champs } = this.form();
    if (!champs.nomComplet.trim() || !champs.email.trim() || (!id && !motDePasse)) {
      this.etat.erreur.set('Le nom, l\'email et le mot de passe (à la création) sont obligatoires.');
      return;
    }
    // Mot de passe vide en modification : l'ancien est conservé
    const demande = { ...champs, ...(motDePasse ? { motDePasse } : {}) };
    const requete = id ? this.api.modifierAgent(id, demande) : this.api.creerAgent(demande);
    this.etat.envoyer(requete, id ? 'Agent modifié.' : 'Agent ajouté.', () => {
      this.annuler();
      this.charger();
    });
  }

  basculer(a: Agent) {
    if (a.actif && !confirm(`Désactiver le compte de ${a.nomComplet} ?`)) return;
    const requete = a.actif ? this.api.desactiverAgent(a.id)
      : this.api.modifierAgent(a.id, { nomComplet: a.nomComplet, email: a.email, matricule: a.matricule, actif: true });
    this.etat.envoyer(requete, a.actif ? 'Compte désactivé.' : 'Compte réactivé.', () => this.charger());
  }
}
