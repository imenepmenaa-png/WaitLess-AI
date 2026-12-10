import { Component } from '@angular/core';
import { Router, RouterOutlet, RouterLink, RouterLinkActive } from '@angular/router';

@Component({
  selector: 'app-admin-layout',
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  templateUrl: './admin-layout.html',
  styleUrl: './admin-layout.scss'
})
export class AdminLayout {
  constructor(private router: Router) {}

  logout() {
    // TEMPORAIRE : plus tard on supprimera aussi le JWT
    this.router.navigate(['/connexion']);
  }
}
