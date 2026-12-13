import { HttpErrorResponse } from '@angular/common/http';
import { signal } from '@angular/core';
import { Observable } from 'rxjs';

// Le backend répond en anglais : traductions des messages les plus courants
const TRADUCTIONS: Record<string, string> = {
  'Email already exists': 'Cet email est déjà utilisé.',
  'Matricule already used': 'Ce matricule est déjà utilisé.',
  'Invalid email address': 'Adresse email invalide.',
  'Password is required': 'Le mot de passe est obligatoire.',
  'Password must be between 8 and 72 characters': 'Le mot de passe doit contenir entre 8 et 72 caractères.',
  'Service ID already exists': 'Cet identifiant de service existe déjà.',
  'Counter number already used in this organisation': 'Ce numéro de guichet existe déjà.',
  'Service belongs to another organisation': "Ce service appartient à une autre organisation.",
  'Agent is already assigned to another counter': 'Cet agent est déjà affecté à un autre guichet.',
  'Agent account is disabled': 'Le compte de cet agent est désactivé.',
  'Counter is disabled': 'Ce guichet est désactivé.',
  'End time must be after start time': "L'heure de fin doit être après l'heure de début.",
  'Schedule overlaps an existing one': 'Cette plage chevauche un horaire existant.',
  'Duration must be positive': 'La durée doit être positive.',
  'Operation conflicts with existing data': "Impossible : des données existantes utilisent cet élément.",
  'Agent or assigned counter not found': "Aucun guichet ne vous est affecté. Contactez l'administrateur.",
  'Counter is not open': "Votre guichet n'est pas ouvert.",
  'No waiting tickets': "Aucun client en attente.",
  'Finish the current ticket first': "Terminez d'abord le ticket en cours.",
  'Destination counter is not open': "Le guichet de destination n'est pas ouvert.",
  'This ticket is not assigned to your counter': "Ce ticket n'est plus à votre guichet.",
};

export function messageErreur(erreur: HttpErrorResponse): string {
  if (erreur.status === 0) return 'Serveur injoignable. Vérifiez que le backend est démarré.';
  const message: string | undefined = erreur.error?.message;
  if (message && TRADUCTIONS[message]) return TRADUCTIONS[message];
  if (erreur.status === 403) return "Accès refusé.";
  if (message) return `Erreur : ${message}`;
  return `Erreur ${erreur.status}. Réessayez.`;
}

// Chargement, erreur et confirmation d'une page
export class EtatPage {
  chargement = signal(false);
  enCours = signal(false);
  erreur = signal('');
  message = signal('');

  // Lecture des données
  charger<T>(requete: Observable<T>, suite: (donnees: T) => void) {
    this.chargement.set(true);
    requete.subscribe({
      next: donnees => {
        suite(donnees);
        this.chargement.set(false);
      },
      error: (erreur: HttpErrorResponse) => {
        this.erreur.set(messageErreur(erreur));
        this.chargement.set(false);
      },
    });
  }

  // Ajout, modification ou désactivation ; enCours bloque les doubles clics
  envoyer(requete: Observable<unknown>, succes: string, suite: () => void) {
    this.enCours.set(true);
    this.erreur.set('');
    this.message.set('');
    requete.subscribe({
      next: () => {
        this.enCours.set(false);
        this.message.set(succes);
        suite();
      },
      error: (erreur: HttpErrorResponse) => {
        this.enCours.set(false);
        this.erreur.set(messageErreur(erreur));
      },
    });
  }
}
