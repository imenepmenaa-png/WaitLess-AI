import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { environment } from '../../environments/environment';

// Les formes des données suivent les DTO du backend

export type StatutTicket =
  'WAITING' | 'CALLED' | 'IN_PROGRESS' | 'ON_HOLD' | 'TRANSFERRED' | 'COMPLETED' | 'CANCELLED' | 'MISSED';

export interface TicketFile {
  numero: string;
  statut: StatutTicket;
  service: string;
  transfere: boolean;
  heureEntree: string;
}

export interface FileAgent {
  enCours: TicketFile[];
  enAttente: TicketFile[];
}

export type StatutGuichet = 'OPEN' | 'CLOSED' | 'PAUSED';

// Un guichet : celui de l'agent ou une destination de transfert
export interface Guichet {
  idGuichet: number;
  numero: string;
  statut: StatutGuichet;
  services: string[];
  enAttente: number;
}

export interface Transfert {
  numero: string;
  guichetOrigine: string;
  guichetDestination: string;
  agent: string;
  motif: string;
  obligatoire: boolean;
  date: string;
}

export interface Transferts {
  entrants: Transfert[];
  sortants: Transfert[];
}

export interface Profil {
  nomComplet: string;
  email: string;
}

export const LIBELLES_GUICHET: Record<StatutGuichet, string> = {
  OPEN: 'Ouvert',
  CLOSED: 'Fermé',
  PAUSED: 'En pause',
};

export type ActionTicket = 'start' | 'hold' | 'resume' | 'complete' | 'missed';

export const LIBELLES: Partial<Record<StatutTicket, string>> = {
  WAITING: 'En attente',
  CALLED: 'Appelé',
  IN_PROGRESS: 'En cours',
  ON_HOLD: 'En pause',
};

export function minutesDepuis(date: string): number {
  return Math.max(0, Math.floor((Date.now() - new Date(date).getTime()) / 60000));
}

// Les pages agent se rafraîchissent toutes les 5 secondes (polling)
export const INTERVALLE_POLLING = 5000;

// Tous les appels de l'espace agent ; le JWT est ajouté par l'intercepteur
@Injectable({ providedIn: 'root' })
export class AgentApi {
  private http = inject(HttpClient);
  private url = `${environment.apiUrl}/agent`;

  file() { return this.http.get<FileAgent>(`${this.url}/queue`); }
  monGuichet() { return this.http.get<Guichet>(`${this.url}/guichet`); }
  destinations() { return this.http.get<Guichet[]>(`${this.url}/guichets`); }
  transferts() { return this.http.get<Transferts>(`${this.url}/transfers`); }
  appeler() { return this.http.post(`${this.url}/next`, {}); }
  agir(numero: string, action: ActionTicket) { return this.http.put(`${this.url}/tickets/${numero}/${action}`, {}); }
  transferer(numero: string, guichetId: number, motif: string) {
    return this.http.put(`${this.url}/tickets/${numero}/transfer`, { guichetId, motif });
  }
  profil() { return this.http.get<Profil>(`${environment.apiUrl}/users/me`); }
}
