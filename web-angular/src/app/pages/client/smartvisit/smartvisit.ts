import { Component, computed, signal } from '@angular/core';

@Component({
  selector: 'app-smartvisit',
  imports: [],
  templateUrl: './smartvisit.html',
  styleUrl: './smartvisit.scss'
})
export class Smartvisit {
  // Données fictives de la procédure Carte grise
  etapes = [
    { nom: 'Administration', fermeture: 14 * 60, duree: 15 },
    { nom: 'Validation', fermeture: 13 * 60 + 30, duree: 10 },
    { nom: 'Caisse', fermeture: 12 * 60, duree: 10 }
  ];
  minParPersonne = 4;

  heure = signal('10:02');
  personnes = signal(3);

  resultat = computed(() => {
    const [h, m] = this.heure().split(':').map(Number);
    const maintenant = h * 60 + m;
    const attente = this.personnes() * this.minParPersonne;
    let t = maintenant + attente;
    let marge = Infinity;
    let limitant = '';
    let ferme = false;

    for (const e of this.etapes) {
      if (maintenant >= e.fermeture) { ferme = true; limitant = e.nom; break; }
      t += e.duree;
      const m2 = e.fermeture - t;
      if (m2 < marge) { marge = m2; limitant = e.nom; }
    }

    const fmt = (x: number) => `${String(Math.floor(x / 60)).padStart(2, '0')}h${String(x % 60).padStart(2, '0')}`;
    if (ferme) return { type: 'non', titre: 'Visite non recommandée', texte: `Le guichet ${limitant} est fermé. Revenez demain matin.`, attente };
    if (marge < 0) return { type: 'non', titre: 'Visite non recommandée', texte: `Fin estimée à ${fmt(t)}, après la fermeture du guichet ${limitant}.`, attente };
    if (marge < 30) return { type: 'risque', titre: 'Attention, risque', texte: `Fin estimée à ${fmt(t)}. Il ne reste que ${marge} min avant la fermeture de ${limitant}.`, attente };
    return { type: 'ok', titre: 'Visite possible', texte: `Fin estimée à ${fmt(t)}. Marge de ${Math.floor(marge / 60)}h${String(marge % 60).padStart(2, '0')} avant la fermeture de ${limitant}.`, attente };
  });

  setHeure(e: Event) { this.heure.set((e.target as HTMLInputElement).value); }
  setPersonnes(e: Event) { this.personnes.set(+(e.target as HTMLInputElement).value); }
}
