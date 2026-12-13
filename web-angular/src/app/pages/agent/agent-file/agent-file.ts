import { Component, inject } from '@angular/core';
import { Actualisation } from '../../../services/actualisation';
import { AgentApi, FileAgent, LIBELLES, minutesDepuis } from '../../../services/agent-api';

// La file complète du guichet (les actions se font sur la page Comptoir)
@Component({
  selector: 'app-agent-file',
  templateUrl: './agent-file.html',
})
export class AgentFile {
  private api = inject(AgentApi);
  libelles = LIBELLES;
  minutes = minutesDepuis;
  file = new Actualisation<FileAgent>(() => this.api.file());
}
