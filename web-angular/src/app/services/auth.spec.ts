import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';
import { environment } from '../../environments/environment';
import { jwtInterceptor } from '../interceptors/jwt-interceptor';
import { Auth, Role } from './auth';

// Faux JWT : seule la partie du milieu est lue par Angular
function token(role: Role, secondes = 3600): string {
  const contenu = { role, exp: Math.floor(Date.now() / 1000) + secondes };
  return `x.${btoa(JSON.stringify(contenu))}.y`;
}

describe('Auth', () => {
  let auth: Auth;
  let serveur: HttpTestingController;

  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        provideHttpClient(withInterceptors([jwtInterceptor])),
        provideHttpClientTesting(),
      ],
    });
    auth = TestBed.inject(Auth);
    serveur = TestBed.inject(HttpTestingController);
  });

  function connecter(role: Role) {
    auth.login('a@exemple.test', 'secret').subscribe();
    serveur.expectOne(`${environment.apiUrl}/auth/login`)
      .flush({ token: token(role), type: role, id: 1, nomComplet: 'Test', email: 'a@exemple.test' });
  }

  it('garde la session du personnel', () => {
    connecter('ADMIN');
    expect(auth.role).toBe('ADMIN');
    expect(auth.nom).toBe('Test');
  });

  it("ne garde pas la session d'un client", () => {
    connecter('CLIENT');
    expect(auth.token).toBeNull();
  });

  it('ignore un token expiré ou illisible', () => {
    localStorage.setItem('token', token('AGENT', -10));
    expect(auth.role).toBeNull();
    localStorage.setItem('token', 'abc');
    expect(auth.role).toBeNull();
  });

  it('ajoute le JWT et déconnecte sur une réponse 401', () => {
    const navigation = vi.spyOn(TestBed.inject(Router), 'navigate').mockResolvedValue(true);
    connecter('AGENT');
    const jeton = auth.token;

    TestBed.inject(HttpClient).get(`${environment.apiUrl}/agent/queue`).subscribe({ error: () => {} });
    const requete = serveur.expectOne(`${environment.apiUrl}/agent/queue`);
    expect(requete.request.headers.get('Authorization')).toBe(`Bearer ${jeton}`);
    requete.flush({}, { status: 401, statusText: 'Unauthorized' });

    expect(auth.token).toBeNull();
    expect(navigation).toHaveBeenCalledWith(['/connexion']);
  });
});
