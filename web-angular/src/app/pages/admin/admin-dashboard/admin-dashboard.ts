import { Component, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { Alertes } from '../../../components/alertes';
import { AdminApi, Guichet, Statistiques } from '../../../services/admin-api';
import { Auth } from '../../../services/auth';
import { EtatPage } from '../../../services/etat-page';

@Component({
  selector: 'app-admin-dashboard',
  imports: [Alertes, RouterLink],
  templateUrl: './admin-dashboard.html',
  styleUrl: './admin-dashboard.scss'
})
export class AdminDashboard implements OnInit {
  private api = inject(AdminApi);
  auth = inject(Auth);
  etat = new EtatPage();

  stats = signal<Statistiques | null>(null);
  guichets = signal<Guichet[]>([]);

  ngOnInit() {
    this.etat.charger(forkJoin([this.api.statistiques(), this.api.guichets()]), ([stats, guichets]) => {
      this.stats.set(stats);
      this.guichets.set(guichets.filter(g => g.actif));
    });
  }
}
