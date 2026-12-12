import { Component, inject } from '@angular/core';
import { RouterOutlet, RouterLink, RouterLinkActive } from '@angular/router';
import { Auth } from '../../services/auth';

@Component({
  selector: 'app-agent-layout',
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  templateUrl: './agent-layout.html',
  styleUrl: './agent-layout.scss'
})
export class AgentLayout {
  auth = inject(Auth);

  logout() {
    this.auth.logout();
  }
}
