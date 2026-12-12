import { Routes } from '@angular/router';
import { roleGuard } from './services/role-guard';
import { AgentLayout } from './layouts/agent-layout/agent-layout';
import { AdminLayout } from './layouts/admin-layout/admin-layout';
import { AgentDashboard } from './pages/agent/agent-dashboard/agent-dashboard';
import { AdminDashboard } from './pages/admin/admin-dashboard/admin-dashboard';
import { AgentFile } from './pages/agent/agent-file/agent-file';
import { TicketsAttente } from './pages/agent/tickets-attente/tickets-attente';
import { Historique } from './pages/agent/historique/historique';
import { MonGuichet } from './pages/agent/mon-guichet/mon-guichet';
import { AgentProfil } from './pages/agent/agent-profil/agent-profil';
import { GestionEmployes } from './pages/admin/gestion-employes/gestion-employes';
import { GestionGuichets } from './pages/admin/gestion-guichets/gestion-guichets';
import { GestionProcedures } from './pages/admin/gestion-procedures/gestion-procedures';
import { GestionServices } from './pages/admin/gestion-services/gestion-services';
import { GestionHoraires } from './pages/admin/gestion-horaires/gestion-horaires';
import { GestionTickets } from './pages/admin/gestion-tickets/gestion-tickets';
import { GestionRendezVous } from './pages/admin/gestion-rendez-vous/gestion-rendez-vous';
import { Statistiques } from './pages/admin/statistiques/statistiques';
import { Parametres } from './pages/admin/parametres/parametres';
import { Landing } from './pages/public/landing/landing';
import { Connexion } from './pages/public/connexion/connexion';

export const routes: Routes = [
  {
    path: 'agent',
    canActivate: [roleGuard('AGENT')],
    component: AgentLayout,
    children: [
      { path: 'dashboard', component: AgentDashboard },
      { path: 'file', component: AgentFile },
      { path: 'tickets', component: TicketsAttente },
      { path: 'historique', component: Historique },
      { path: 'guichet', component: MonGuichet },
      { path: 'profil', component: AgentProfil },
      { path: '', redirectTo: 'dashboard', pathMatch: 'full' }
    ]
  },
  {
    path: 'admin',
    canActivate: [roleGuard('ADMIN')],
    component: AdminLayout,
    children: [
      { path: 'dashboard', component: AdminDashboard },
      { path: 'employes', component: GestionEmployes },
      { path: 'guichets', component: GestionGuichets },
      { path: 'procedures', component: GestionProcedures },
      { path: 'services', component: GestionServices },
      { path: 'horaires', component: GestionHoraires },
      { path: 'tickets', component: GestionTickets },
      { path: 'rendez-vous', component: GestionRendezVous },
      { path: 'statistiques', component: Statistiques },
      { path: 'parametres', component: Parametres },
      { path: '', redirectTo: 'dashboard', pathMatch: 'full' }
    ]
  },
  { path: '', component: Landing },
  { path: 'connexion', component: Connexion },
  { path: '**', redirectTo: '' }
];
