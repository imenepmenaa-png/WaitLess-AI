import { Component, OnInit, inject, signal } from '@angular/core';
import { forkJoin } from 'rxjs';
import { Alertes } from '../../../components/alertes';
import { AdminApi, DocumentRequis, Etape, Guichet, Procedure, Service } from '../../../services/admin-api';
import { EtatPage } from '../../../services/etat-page';

const ETAPE = (): Etape => ({ id: null, libelle: '', dureeEstimee: null, guichetId: null });
const DOCUMENT = (): DocumentRequis =>
  ({ id: null, nom: '', description: null, obligatoire: true, signatureRequise: false, cachetRequis: false });
const VIDE = () => ({
  id: null as number | null, nom: '', description: '', dureeEstimee: null as number | null, serviceId: '',
  etapes: [ETAPE()], documentsRequis: [] as DocumentRequis[],
});

@Component({
  selector: 'app-gestion-procedures',
  imports: [Alertes],
  templateUrl: './gestion-procedures.html',
  styleUrl: './gestion-procedures.scss'
})
export class GestionProcedures implements OnInit {
  private api = inject(AdminApi);
  etat = new EtatPage();

  procedures = signal<Procedure[]>([]);
  services = signal<Service[]>([]);
  guichets = signal<Guichet[]>([]);
  form = signal(VIDE());

  ngOnInit() {
    this.charger();
  }

  charger() {
    const tout = forkJoin([this.api.procedures(), this.api.services(), this.api.guichets()]);
    this.etat.charger(tout, ([procedures, services, guichets]) => {
      this.procedures.set(procedures);
      this.services.set(services);
      this.guichets.set(guichets);
    });
  }

  nomService(id: string) {
    return this.services().find(s => s.idService === id)?.nomService ?? '—';
  }

  numeroGuichet(id: number | null) {
    return this.guichets().find(g => g.idGuichet === id)?.numero;
  }

  ajouterEtape() {
    this.form().etapes.push(ETAPE());
  }

  // L'ordre de la liste est l'ordre des étapes
  monter(i: number) {
    const etapes = this.form().etapes;
    [etapes[i - 1], etapes[i]] = [etapes[i], etapes[i - 1]];
  }

  ajouterDocument() {
    this.form().documentsRequis.push(DOCUMENT());
  }

  modifier(p: Procedure) {
    // Copie : annuler ne doit pas changer la liste. Les id sont gardés pour modifier les mêmes lignes.
    this.form.set({
      id: p.id, nom: p.nom, description: p.description ?? '', dureeEstimee: p.dureeEstimee, serviceId: p.serviceId,
      etapes: p.etapes.map(e => ({ ...e })), documentsRequis: p.documentsRequis.map(d => ({ ...d })),
    });
  }

  annuler() {
    this.form.set(VIDE());
  }

  enregistrer() {
    const { id, ...demande } = this.form();
    if (!demande.nom.trim() || !demande.serviceId) {
      this.etat.erreur.set('Le nom et le service sont obligatoires.');
      return;
    }
    if (demande.etapes.some(e => !e.libelle.trim()) || demande.documentsRequis.some(d => !d.nom.trim())) {
      this.etat.erreur.set('Chaque étape et chaque document doit avoir un nom.');
      return;
    }
    const requete = id ? this.api.modifierProcedure(id, demande) : this.api.creerProcedure(demande);
    this.etat.envoyer(requete, id ? 'Procédure modifiée.' : 'Procédure ajoutée.', () => {
      this.annuler();
      this.charger();
    });
  }

  basculer(p: Procedure) {
    if (p.actif && !confirm(`Désactiver la procédure « ${p.nom} » ?`)) return;
    const requete = p.actif ? this.api.desactiverProcedure(p.id)
      : this.api.modifierProcedure(p.id, { ...p, actif: true });
    this.etat.envoyer(requete, p.actif ? 'Procédure désactivée.' : 'Procédure réactivée.', () => this.charger());
  }
}
