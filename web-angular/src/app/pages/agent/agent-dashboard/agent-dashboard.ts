import { DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { forkJoin } from 'rxjs';
import { Alertes } from '../../../components/alertes';
import { Actualisation } from '../../../services/actualisation';
import {
  ActionTicket, AgentApi, FileAgent, Guichet, LIBELLES, LIBELLES_GUICHET, TicketFile, Transferts, minutesDepuis,
} from '../../../services/agent-api';
import { EtatPage } from '../../../services/etat-page';

interface Comptoir {
  file: FileAgent;
  guichet: Guichet;
  destinations: Guichet[];
  transferts: Transferts;
}

// Page « Comptoir » : le ticket au guichet, le transfert et la file
@Component({
  selector: 'app-agent-dashboard',
  imports: [Alertes, DatePipe],
  templateUrl: './agent-dashboard.html',
  styleUrl: './agent-dashboard.scss'
})
export class AgentDashboard {
  private api = inject(AgentApi);
  etat = new EtatPage();
  libelles = LIBELLES;
  libellesGuichet = LIBELLES_GUICHET;
  minutes = minutesDepuis;
  aujourdhui = new Date().toLocaleDateString('fr-FR', { weekday: 'long', day: 'numeric', month: 'long' });

  destinationChoisie = signal<number | null>(null);
  note = signal('');
  alerte = signal('');
  // Clients transférés déjà vus : sert à signaler seulement les nouveaux
  private transferesVus: Set<string> | null = null;

  comptoir = new Actualisation<Comptoir>(
    () => forkJoin({
      file: this.api.file(),
      guichet: this.api.monGuichet(),
      destinations: this.api.destinations(),
      transferts: this.api.transferts(),
    }),
    donnees => this.signalerArrivees(donnees),
  );

  enAttente = computed(() => this.comptoir.donnees()?.file.enAttente ?? []);
  guichet = computed(() => this.comptoir.donnees()?.guichet ?? null);
  destinations = computed(() => this.comptoir.donnees()?.destinations ?? []);
  // Le guichet sélectionné peut avoir fermé depuis le clic
  destinationOuverte = computed(() =>
    this.destinations().some(g => g.idGuichet === this.destinationChoisie() && g.statut === 'OPEN'));
  // Le ticket qui occupe le guichet ; les tickets en pause sont listés à part
  courant = computed(() =>
    this.comptoir.donnees()?.file.enCours.find(t => t.statut !== 'ON_HOLD') ?? null);
  enPause = computed(() =>
    this.comptoir.donnees()?.file.enCours.filter(t => t.statut === 'ON_HOLD') ?? []);
  // Dernier transfert reçu pour le ticket au guichet (liste triée du plus récent au plus ancien)
  origine = computed(() => this.transfertRecu(this.courant()));
  attenteMoyenne = computed(() => {
    const file = this.enAttente();
    if (file.length === 0) return null;
    return Math.round(file.reduce((total, t) => total + minutesDepuis(t.heureEntree), 0) / file.length);
  });

  private transfertRecu(ticket: TicketFile | null) {
    if (!ticket?.transfere) return null;
    return this.comptoir.donnees()?.transferts.entrants.find(t => t.numero === ticket.numero) ?? null;
  }

  private signalerArrivees(donnees: Comptoir) {
    const transferes = donnees.file.enAttente.filter(t => t.transfere).map(t => t.numero);
    const vus = this.transferesVus;
    if (vus) {
      const nouveaux = transferes.filter(numero => !vus.has(numero));
      if (nouveaux.length) this.alerte.set(`Nouveau client transféré : ${nouveaux.join(', ')}`);
    }
    this.transferesVus = new Set(transferes);
  }

  appeler() {
    this.executer(this.api.appeler(), 'Client appelé.');
  }

  agir(numero: string, action: ActionTicket, succes: string) {
    this.executer(this.api.agir(numero, action), succes);
  }

  transferer(numero: string) {
    const guichetId = this.destinationChoisie();
    const motif = this.note().trim();
    if (guichetId === null || !this.destinationOuverte() || !motif) return;
    this.executer(this.api.transferer(numero, guichetId, motif), `Ticket ${numero} transféré. Le client est notifié.`, () => {
      this.destinationChoisie.set(null);
      this.note.set('');
    });
  }

  setNote(e: Event) { this.note.set((e.target as HTMLInputElement).value); }

  private executer(requete: ReturnType<AgentApi['appeler']>, succes: string, suite: () => void = () => {}) {
    this.etat.envoyer(requete, succes, () => {
      suite();
      this.comptoir.rafraichir();
    });
  }
}
