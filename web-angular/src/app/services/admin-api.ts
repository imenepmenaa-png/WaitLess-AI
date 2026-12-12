import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { environment } from '../../environments/environment';

// Les formes des données suivent les DTO du backend

export interface Organisation {
  idOrganisation: number;
  nom: string;
}

export interface Service {
  idService: string;
  nomService: string;
  description: string | null;
  dureeMoyenneMinutes: number | null;
  priorite: number | null;
  organisationId: number | null;
  actif: boolean;
}

export type StatutGuichet = 'OPEN' | 'CLOSED' | 'PAUSED';

export interface Guichet {
  idGuichet: number;
  numero: string;
  statut: StatutGuichet;
  organisation: string;
  organisationId: number;
  actif: boolean;
  serviceIds: string[];
  agent: { id: number; nomComplet: string } | null;
}

export interface GuichetDemande {
  numero: string;
  organisationId: number;
  statut?: StatutGuichet;
  serviceIds?: string[];
  actif?: boolean;
}

export interface Agent {
  id: number;
  nomComplet: string;
  email: string;
  matricule: string | null;
  actif: boolean;
  guichetId: number | null;
}

export interface AgentDemande {
  nomComplet: string;
  email: string;
  motDePasse?: string;
  matricule?: string | null;
  actif?: boolean;
}

export interface Horaire {
  id: number;
  serviceId: string;
  jour: string;
  heureDebut: string;
  heureFin: string;
}

export interface Etape {
  id: number | null;
  libelle: string;
  dureeEstimee: number | null;
  guichetId: number | null;
}

export interface DocumentRequis {
  id: number | null;
  nom: string;
  description: string | null;
  obligatoire: boolean;
  signatureRequise: boolean;
  cachetRequis: boolean;
}

export interface ProcedureDemande {
  nom: string;
  description: string | null;
  dureeEstimee: number | null;
  serviceId: string;
  actif?: boolean;
  etapes: Etape[];
  documentsRequis: DocumentRequis[];
}

export interface Procedure extends ProcedureDemande {
  id: number;
  actif: boolean;
}

export interface Statistiques {
  clients: number;
  guichetsActifs: number;
  ticketsDuJour: number;
  enAttente: number;
  termines: number;
  transferts: number;
  tempsMoyenAttente: number | null;
  tempsMoyenTraitement: number | null;
  services: {
    idService: string;
    nomService: string;
    ticketsDuJour: number;
    enAttente: number;
    termines: number;
    tempsMoyenAttente: number | null;
    tempsMoyenTraitement: number | null;
  }[];
  affluenceParHeure: { heure: number; tickets: number }[];
}

// Tous les appels à /api/admin ; le JWT est ajouté par l'intercepteur
@Injectable({ providedIn: 'root' })
export class AdminApi {
  private http = inject(HttpClient);
  private url = `${environment.apiUrl}/admin`;

  statistiques() { return this.http.get<Statistiques>(`${this.url}/statistics`); }

  organisations() { return this.http.get<Organisation[]>(`${this.url}/organisations`); }
  creerOrganisation(nom: string) { return this.http.post(`${this.url}/organisations`, { nom }); }

  services() { return this.http.get<Service[]>(`${this.url}/services`); }
  creerService(s: Partial<Service>) { return this.http.post(`${this.url}/services`, s); }
  modifierService(id: string, s: Partial<Service>) { return this.http.put(`${this.url}/services/${id}`, s); }
  desactiverService(id: string) { return this.http.delete(`${this.url}/services/${id}`); }

  guichets() { return this.http.get<Guichet[]>(`${this.url}/guichets`); }
  creerGuichet(g: GuichetDemande) { return this.http.post(`${this.url}/guichets`, g); }
  modifierGuichet(id: number, g: GuichetDemande) { return this.http.put(`${this.url}/guichets/${id}`, g); }
  desactiverGuichet(id: number) { return this.http.delete(`${this.url}/guichets/${id}`); }
  affecterAgent(id: number, agentId: number) { return this.http.put(`${this.url}/guichets/${id}/agent`, { agentId }); }
  retirerAgent(id: number) { return this.http.delete(`${this.url}/guichets/${id}/agent`); }

  agents() { return this.http.get<Agent[]>(`${this.url}/agents`); }
  creerAgent(a: AgentDemande) { return this.http.post(`${this.url}/agents`, a); }
  modifierAgent(id: number, a: AgentDemande) { return this.http.put(`${this.url}/agents/${id}`, a); }
  desactiverAgent(id: number) { return this.http.delete(`${this.url}/agents/${id}`); }

  horaires() { return this.http.get<Horaire[]>(`${this.url}/schedules`); }
  creerHoraire(h: Omit<Horaire, 'id'>) { return this.http.post(`${this.url}/schedules`, h); }
  modifierHoraire(id: number, h: Omit<Horaire, 'id'>) { return this.http.put(`${this.url}/schedules/${id}`, h); }
  supprimerHoraire(id: number) { return this.http.delete(`${this.url}/schedules/${id}`); }

  procedures() { return this.http.get<Procedure[]>(`${this.url}/procedures`); }
  creerProcedure(p: ProcedureDemande) { return this.http.post(`${this.url}/procedures`, p); }
  modifierProcedure(id: number, p: ProcedureDemande) { return this.http.put(`${this.url}/procedures/${id}`, p); }
  desactiverProcedure(id: number) { return this.http.delete(`${this.url}/procedures/${id}`); }
}
