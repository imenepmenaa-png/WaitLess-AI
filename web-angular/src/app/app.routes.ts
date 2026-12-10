import { Routes } from '@angular/router';
import { ClientLayout } from './layouts/client-layout/client-layout';
import { AgentLayout } from './layouts/agent-layout/agent-layout';
import { AdminLayout } from './layouts/admin-layout/admin-layout';
import { ClientDashboard } from './pages/client/client-dashboard/client-dashboard';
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
import { Inscription } from './pages/public/inscription/inscription';
import { PrendreTicket } from './pages/client/prendre-ticket/prendre-ticket';
import { MesTickets } from './pages/client/mes-tickets/mes-tickets';
import { Smartvisit } from './pages/client/smartvisit/smartvisit';
import { RendezVous } from './pages/client/rendez-vous/rendez-vous';
import { Notifications } from './pages/client/notifications/notifications';
import { Profil } from './pages/client/profil/profil';
import { Voicedoc } from './pages/client/voicedoc/voicedoc';

export const routes: Routes = [
  {
    path: 'client',
    component: ClientLayout,
    children: [
      { path: 'dashboard', component: ClientDashboard },
      { path: 'prendre-ticket', component: PrendreTicket },
      { path: 'tickets', component: MesTickets },
      { path: 'rendez-vous', component: RendezVous },
      { path: 'smartvisit', component: Smartvisit },
      { path: 'voicedoc', component: Voicedoc },
      { path: 'notifications', component: Notifications },
      { path: 'profil', component: Profil },
      { path: '', redirectTo: 'dashboard', pathMatch: 'full' }
    ]
  },
  {
    path: 'agent',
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
  { path: 'inscription', component: Inscription }
];
