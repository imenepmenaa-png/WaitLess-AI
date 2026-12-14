# WaitLess AI — Identité visuelle « Le Rail » (validée)

Référence visuelle : les 4 images dans `docs/design/` (direction artistique, accueil mobile, suivi mobile, comptoir web agent).
S'applique à Angular (Admin/Agent) ET à Flutter (Client). Aucun changement de fonctionnalité ou de logique métier pour des raisons esthétiques.

## Concept
La file d'attente est dessinée comme un **rail de points** : chaque point gris = une personne, **l'anneau émeraude = le client**. Ce motif apparaît dans le logo, le suivi mobile et la file de l'agent.

## Couleurs (aucun bleu, orange ou violet, même dans les graphiques)
| Rôle | Couleur |
|---|---|
| Fond | `#F7F8F5` (ivoire) |
| Cartes / surfaces | `#FFFFFF` |
| Anneau et éléments sans texte | `#009B70` (émeraude) |
| Zones, badges, fonds d'icônes | `#DDF5EA` (vert doux) |
| Texte principal | `#202522` |
| Texte vert (petit texte) | `#00845F` · très foncé `#00684B` · sur vert doux `#1D3A2E` |
| Texte secondaire | `#5E6762` |
| Décor, points du rail | `#A5ADA8`, `#CBD1CD` |
| Séparateurs | `#EDF0EC`, bordures `#E3E7E2` |
| Toute surface avec texte blanc (boutons, élément actif, carte émeraude) | `#00835F` |

## Typographie (sans-serif uniquement)
- **Sora** (700–800) : numéros de tickets, chiffres, titres. Interlettrage serré (`letter-spacing: -0.03em` à `-0.05em`). Format des tickets : `A-024`.
- **Figtree** (400–700) : tout le texte d'interface.
- Tailles indicatives : numéro héros 52–112 px (mobile) / 84 px (web) ; titres 17–28 px ; texte 13–15 px ; libellés 11–12 px.
- Angular : Google Fonts. Flutter : paquet `google_fonts` (ou fichiers .ttf dans `assets/fonts`).

## Formes et espacements
- Rayons : grandes cartes 28 px, cartes moyennes 20–24 px, champs 14 px, badges et boutons ronds en pilule.
- Ombres : **très légères** seulement, teintées de vert (`0 14px 34px rgba(0,80,56,0.08)`), sur la carte principale et la barre de navigation. Jamais d'ombre forte.
- Espacement : marges d'écran 16–20 px (mobile), 20–32 px (web) ; grille de 4 px.
- Un seul « chiffre héros » par écran ; le reste reste discret.
- Cibles tactiles ≥ 44 px. Contraste du texte ≥ 4.5:1.

## Composants communs (même dessin en Angular et Flutter)
- **Rail** : points 7–11 px + anneau émeraude (bordure 3–4 px) + ligne vert doux.
- **Parcours** : 4 segments horizontaux (accueil) ou ligne verticale avec pastilles (suivi).
- **Badge statut** : pilule vert doux, texte `#00684B`, gras.
- **Bouton principal** : fond `#00835F`, texte blanc ; secondaire : blanc avec bordure `#D6DBD5` ; sombre `#202522` pour confirmer.
- **Tuile service** : carte blanche, icône dans un carré arrondi vert doux.
- **Icônes** : traits simples (style Lucide), jamais d'emoji. Le robot SmartVisit et les illustrations (`docs/design/images/`) sont autorisés.
- **Logo** : 2 points gris + anneau émeraude, texte « WaitLess **AI** » en Sora. Sur mobile : le « W » à trois têtes de la maquette.

## Écrans de référence
- **Mobile : la référence est `docs/design/images/exemple-mobile.png`** (elle remplace l'ancienne maquette d'accueil) : en-tête logo, illustration de la mairie, carte ticket avec parcours, carte SmartVisit avec le robot, tuiles « Mes services », bannière, navigation flottante (Accueil, Mes Tickets, Rendez-vous, Plus).
- Mobile suivi : zone vert doux avec « 11 personnes » et le rail, carte ticket/attente/passage, parcours vertical, message de transfert, bouton « Me prévenir ».
- Web agent « Comptoir » : menu latéral blanc, carte émeraude « Au guichet », statistiques, panneau **Transférer le client** (cartes de guichets), file « Le rail ».
