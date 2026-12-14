# ai-service

Service Python (FastAPI + scikit-learn) qui estime le temps d'attente et reconnaît la démarche demandée (VoiceDoc). Appelé uniquement par le backend Spring Boot, sur `localhost:8000`.

## Lancement (PowerShell, depuis `ai-service/`)

Première fois :

```powershell
python -m venv .venv
```

```powershell
.\.venv\Scripts\python.exe -m pip install -r requirements.txt
```

Ensuite (MySQL doit être démarré) :

```powershell
.\.venv\Scripts\python.exe -m uvicorn app:app --port 8000
```

La base est lue avec `DB_USERNAME` et `DB_PASSWORD` de `backend/.env`. Autres variables possibles : `DB_HOST`, `DB_PORT` (3307), `DB_NAME` (`waitless_ai`). Côté backend, l'adresse du service se change avec `AI_SERVICE_URL`.

Tests (sans base) :

```powershell
.\.venv\Scripts\python.exe -m pytest
```

## `POST /predict`

```json
{"serviceId": "SRV-PERMIS", "position": 3, "guichetsActifs": 1, "heure": 10, "jour": 1, "dureeMoyenne": 10}
```

`jour` : 1 = lundi. Réponses :

```json
{"disponible": true, "minutes": 18, "exemples": 52}
{"disponible": false, "raison": "12 tickets exploitables, il en faut au moins 30"}
```

Documentation interactive : <http://localhost:8000/docs>.

## Le modèle

- **Données** : le premier passage de chaque ticket réellement appelé (`etapes_parcours`). La valeur à prédire est `heure_appel - heure_entree`, en minutes.
- **Variables** : position dans la file, guichets actifs, service, heure, jour, durée moyenne de traitement du service.
- **Position** : recalculée (personnes du même service arrivées avant et pas encore appelées, plus une).
- **Guichets actifs** : la base ne garde pas l'historique d'ouverture ; on compte les guichets qui ont appelé ce service ce jour-là.
- **Algorithme** : `RandomForestRegressor`, 100 arbres. Réentraîné au plus toutes les 5 minutes.
- **Seuils** : au moins 30 exemples au total et 5 pour le service demandé, et une heure comprise dans celles de l'historique, sinon `disponible: false`.

Avec peu de données, la précision est faible et n'a pas été mesurée. Si la base contient les données de démonstration, le modèle apprend sur ces données fictives.

## `POST /assistant` (VoiceDoc)

Spring Boot envoie la phrase du client et les démarches de la base :

```json
{"texte": "je veux renouveler ma carte grise",
 "procedures": [{"id": 3, "nom": "Duplicata de carte grise", "description": "...", "motsCles": "renouveler ..."}]}
```

Réponse : `{"procedureId": 3, "score": 0.564}`, ou `procedureId: null` si le score est sous le seuil.

- **Méthode** : TF-IDF puis similarité cosinus, texte en minuscules et sans accents, mots courants ignorés.
- **Seuil** : 0,24, réglé sur les 6 démarches de démonstration. À revoir si les démarches changent.
- **Limites** : ni fautes de frappe, ni pluriels, ni synonymes absents des mots-clés.
