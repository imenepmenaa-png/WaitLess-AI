# WaitLess AI

Gestion intelligente des files d'attente administratives, appliquée au **Service des Mines de Tunis**.
Projet universitaire ING4 GLOPS.

> Les organisations, personnes et données de démonstration sont **fictives**.

## Sommaire

1. [Présentation](#1-présentation)
2. [Architecture](#2-architecture)
3. [Fonctionnalités](#3-fonctionnalités)
4. [Technologies et versions](#4-technologies-et-versions)
5. [Installation et lancement](#5-installation-et-lancement)
6. [Comptes de démonstration](#6-comptes-de-démonstration)
7. [Ports, structure et dépannage](#7-ports-structure-et-dépannage)
8. [Limites et perspectives](#8-limites-et-perspectives)

---

## 1. Présentation

### Le problème

Dans une administration, le citoyen attend sur place sans savoir combien de temps. Une démarche passe souvent par plusieurs guichets : il doit alors reprendre un ticket et refaire la queue. L'administration, de son côté, a peu de visibilité sur ses files.

### La solution

WaitLess AI permet au citoyen de prendre un **ticket virtuel** depuis son mobile, de suivre sa place en direct et de recevoir des notifications. L'agent gère la file de son guichet et **transfère** le client vers un autre guichet sans lui faire perdre son ticket. L'administrateur configure les services et consulte les statistiques.

### Le concept « Le Rail »

L'identité visuelle représente la file comme un **rail de points** : chaque point gris est une personne devant vous, l'anneau émeraude, c'est **vous**. Le même ticket suit le client sur tout son parcours, d'un guichet à l'autre. Détails dans [DESIGN.md](docs/design/DESIGN.md).

## 2. Architecture

```
 ┌──────────────────────┐        ┌──────────────────────┐
 │   Flutter (mobile)   │        │    Angular (web)     │
 │        CLIENT        │        │    ADMIN et AGENT    │
 └──────────┬───────────┘        └──────────┬───────────┘
            │          REST + JSON + JWT    │
            └───────────────┬───────────────┘
                            ▼
                 ┌─────────────────────┐   POST /predict   ┌──────────────────┐
                 │     Spring Boot     │ ────────────────► │  Service IA      │
                 │     API : 8081      │                   │  Python : 8000   │
                 └───┬─────────────┬───┘                   └────────┬─────────┘
                     │             │  notifications                 │ lecture de
                     │             ▼                                │ l'historique
                     │      ┌─────────────┐                         │
                     │      │    Kafka    │                         │
                     │      │    : 9092   │                         │
                     │      └──────┬──────┘                         │
                     ▼             ▼                                ▼
                 ┌──────────────────────────────────────────────────────┐
                 │          MySQL / MariaDB : 3307 (waitless_ai)        │
                 └──────────────────────────────────────────────────────┘
```

Le backend suit les couches **Controller → Service → Repository → base**.

### Rôles

| Rôle | Application | Ce qu'il peut faire |
|---|---|---|
| **CLIENT** | Flutter | S'inscrire, prendre et annuler un ticket, suivre la file et son parcours, consulter les démarches et documents requis, prendre rendez-vous, lire ses notifications, modifier son profil, utiliser SmartVisit |
| **AGENT** | Angular | Gérer la file de son guichet : appeler le suivant, démarrer, mettre en pause, reprendre, terminer, marquer absent, transférer |
| **ADMIN** | Angular | Gérer les services, démarches, guichets, horaires et comptes agents ; consulter les statistiques |

La sécurité repose sur des jetons **JWT** ; les rôles sont vérifiés par le backend et les mots de passe sont hachés avec **BCrypt**.

## 3. Fonctionnalités

### File d'attente
Ticket virtuel par service, position, nombre de personnes devant et temps estimé, actualisés régulièrement. Statuts : `WAITING`, `CALLED`, `IN_PROGRESS`, `ON_HOLD`, `TRANSFERRED`, `COMPLETED`, `CANCELLED`, `MISSED`.

### Transfert entre guichets
Fonction principale du projet. L'agent envoie le client vers un autre guichet ouvert, avec un motif. Le client **garde le même ticket**, devient **prioritaire** dans la nouvelle file et voit son parcours complet (`EtapeParcours` et `TransfertGuichet`).

### Notifications (Kafka)
Ticket créé, tour qui approche, appel, transfert, annulation.

`TicketService` → `NotificationProducer` → topic `notifications` → `NotificationConsumer` → table `notifications`

L'application mobile les lit par interrogation périodique (*polling*).

### Statistiques
Pour la journée en cours : tickets, en attente, terminés, transferts, temps moyens d'attente et de traitement, détail par service.

### Estimation du temps d'attente
Un modèle **Random Forest** (scikit-learn) apprend sur l'historique des tickets : position, guichets actifs, service, heure, jour et durée moyenne de traitement. Spring Boot l'interroge avec les valeurs actuelles du ticket.

Si le service IA est arrêté ou les données insuffisantes, le backend applique une formule : *personnes devant × durée moyenne ÷ guichets ouverts*. L'écran indique toujours l'origine du chiffre : **« estimé par l'IA »** ou **« estimation simple »**. Détails dans [ai-service/README.md](ai-service/README.md).

### SmartVisit AI
Le client choisit un service et voit l'**affluence** (faible, moyenne, élevée), le **temps d'attente estimé** et un **conseil** : « Venez maintenant » ou « Meilleur moment : … ». L'affluence et le conseil sont des règles simples calculées sur les données réelles de la base ; seul le temps estimé vient du modèle.

## 4. Technologies et versions

| Partie | Technologies |
|---|---|
| Backend | Java 21 (compilé avec le JDK 25.0.2), Spring Boot 4.2.0 (Web MVC, Data JPA, Security, Validation, Kafka), JJWT 0.12.6, Maven (wrapper) |
| Base de données | MariaDB 10.4.32 (XAMPP) |
| Messagerie | Apache Kafka 4.4.0 (image Docker, mode KRaft) ; Docker 29.9.2 |
| Web | Angular 22.2, TypeScript 6.0, RxJS 7.8, Node.js 24.16, npm 11.13, Vitest 5 |
| Mobile | Flutter 3.50.2, Dart 3.14.2 ; `http` 1.6.0, `shared_preferences` 2.5.6, `google_fonts` 9.0.0, `material_ui` 1.11.1 |
| Service IA | Python 3.14.7, FastAPI 0.168.1, Uvicorn 0.57.0, scikit-learn 1.10.0, PyMySQL 1.2.4 |

## 5. Installation et lancement

Les commandes sont en **PowerShell**, à partir de la racine `waitless-ai/` sauf indication. Chaque service lancé garde son terminal ouvert.

### Prérequis

- XAMPP (MySQL/MariaDB configuré sur le **port 3307**)
- JDK 21 ou plus
- Docker Desktop (démarré)
- Python 3.14
- Node.js 24 et npm
- Flutter et Google Chrome (ou un autre navigateur)

### Étape 1 — MySQL

Dans le panneau XAMPP, démarrer **MySQL**. Si le port est encore 3306, le changer dans `my.ini` (`port=3307`) puis redémarrer MySQL.

### Étape 2 — Base de démonstration

> **Attention :** l'import **supprime et recrée** les tables de la base `waitless_ai`. Le backend doit être arrêté.

```powershell
& C:\xampp\mysql\bin\mysql.exe -h 127.0.0.1 -P 3307 -u root -p --default-character-set=utf8mb4 -e "source database/waitless_ai.sql"
```

Au mot de passe demandé, appuyer sur Entrée si `root` n'en a pas. On peut aussi passer par phpMyAdmin (démarrer Apache) → **Importer** → `database/waitless_ai.sql`.

Les tickets « du jour » sont datés de l'import : **importer le jour de la démonstration**, de préférence en journée.

### Étape 3 — Fichier `.env`

Une seule fois. Si `backend/.env` existe déjà, ne pas l'écraser.

```powershell
Copy-Item backend\.env.example backend\.env
```

Renseigner dans `backend/.env` :

| Variable | Valeur |
|---|---|
| `DB_USERNAME`, `DB_PASSWORD` | compte MySQL (souvent `root`, mot de passe vide) |
| `JWT_SECRET` | secret aléatoire d'au moins 32 caractères |
| `ADMIN_EMAIL`, `ADMIN_PASSWORD` | facultatif avec la base de démonstration, qui contient déjà un ADMIN |

Ce fichier n'est jamais commité.

### Étape 4 — Kafka

```powershell
docker compose up -d
```

### Étape 5 — Backend (port 8081)

Dans un nouveau terminal. Adapter `JAVA_HOME` à l'emplacement du JDK.

```powershell
cd backend
```

```powershell
$env:JAVA_HOME = "$HOME\.jdks\openjdk-25.0.2"; .\mvnw.cmd spring-boot:run
```

### Étape 6 — Service IA (port 8000)

Dans un nouveau terminal. Les deux premières commandes après `cd` ne servent que la première fois.

```powershell
cd ai-service
```

```powershell
python -m venv .venv
```

```powershell
.\.venv\Scripts\python.exe -m pip install -r requirements.txt
```

```powershell
.\.venv\Scripts\python.exe -m uvicorn app:app --port 8000
```

### Étape 7 — Web Angular (port 4200)

Dans un nouveau terminal.

```powershell
cd web-angular
```

```powershell
npm install
```

```powershell
npm start
```

Ouvrir <http://localhost:4200> et se connecter en ADMIN ou AGENT.

### Étape 8 — Application Flutter (port 5000)

Dans un nouveau terminal.

```powershell
cd mobile-flutter
```

```powershell
flutter pub get
```

```powershell
flutter run -d web-server --web-port 5000
```

Ouvrir <http://localhost:5000> et se connecter en CLIENT. Ce port est imposé : le backend n'autorise (CORS) que les origines `localhost:4200` et `localhost:5000`.

### Arrêt

`Ctrl+C` dans chaque terminal (`q` pour Flutter), puis à la racine :

```powershell
docker compose down
```

Les messages du conteneur Kafka sont alors supprimés ; les notifications déjà enregistrées restent dans MySQL.

### Tests

| Partie | Dossier | Commande |
|---|---|---|
| Backend (MySQL démarré, Kafka embarqué) | `backend/` | `.\mvnw.cmd test` |
| Web | `web-angular/` | `npm test` |
| Mobile | `mobile-flutter/` | `flutter test` |
| Service IA | `ai-service/` | `.\.venv\Scripts\python.exe -m unittest` |

Les tests backend utilisent la base configurée (`waitless_ai`) : les lancer de préférence **avant** d'importer la base de démonstration.

## 6. Comptes de démonstration

Comptes fictifs de [database/waitless_ai.sql](database/waitless_ai.sql), à ne jamais utiliser en production.

**ADMIN (web)** — mot de passe `Admin@Mines2026`

| Email |
|---|
| `hichem.trabelsi@mines-tunis.example` |

**AGENTS (web)** — mot de passe `Agent@Mines2026`

| Guichet | Email | Services |
|---|---|---|
| 1 | `sonia.benamor@mines-tunis.example` | Immatriculation, mutation |
| 2 | `walid.gharbi@mines-tunis.example` | Mutation, duplicata |
| 3 | `nadia.jlassi@mines-tunis.example` | Permis de conduire |
| 4 | `mehdi.chaabane@mines-tunis.example` | Visite technique |
| 5 | `rim.mansouri@mines-tunis.example` | Immatriculation, duplicata |

**CLIENTS (mobile)** — mot de passe `Client@Mines2026`, adresses en `@courriel.example`

`yasmine.bensalah` · `ahmed.khelifi` · `mariem.bouazizi` · `sami.dridi` · `ines.hamdi` · `oussama.mejri` · `salma.ayari` · `fares.zouari` · `amira.sassi` · `khalil.ferchichi`

### Scénario conseillé (juste après l'import)

1. **Client** `yasmine.bensalah@courriel.example` : son ticket a été transféré au guichet 5, où il est prioritaire.
2. **Agent** `rim.mansouri@mines-tunis.example` (guichet 5, libre) : appeler le suivant ; c'est ce client.
3. **Client** `khalil.ferchichi@courriel.example` : aucun ticket en cours, il peut en prendre un.
4. **Admin** : consulter les statistiques du jour.

## 7. Ports, structure et dépannage

### Ports

| Port | Service |
|---|---|
| 3307 | MySQL / MariaDB |
| 4200 | Web Angular |
| 5000 | Application Flutter |
| 8000 | Service IA |
| 8081 | API Spring Boot |
| 9092 | Kafka |

### Structure

```
waitless-ai/
├── backend/             API Spring Boot (package com.mines.waitless)
├── web-angular/         Web ADMIN et AGENT
├── mobile-flutter/      Application CLIENT
├── ai-service/          Service IA Python
├── database/            Script SQL de démonstration
├── docs/design/         Identité visuelle « Le Rail »
├── postman/             Espace de travail Postman
├── cours.document/      Résumé des concepts du cours
├── docker-compose.yml   Broker Kafka
└── cahier-des-charges.md
```

### Problèmes fréquents

| Problème | Solution |
|---|---|
| Le backend ne démarre pas : connexion à la base refusée | Démarrer MySQL dans XAMPP, vérifier le port 3307 et `DB_PASSWORD` |
| Erreur au démarrage sur le secret JWT | `JWT_SECRET` absent ou de moins de 32 caractères |
| `JAVA_HOME` incorrect ou « release version 21 not supported » | Pointer `JAVA_HOME` vers un JDK 21 ou plus |
| `.env` ignoré | Lancer le backend **depuis `backend/`** |
| Port 8081, 4200 ou 5000 déjà utilisé | Fermer l'ancien terminal du service concerné |
| Connexion impossible avec un compte de démonstration | Réimporter la base ; vérifier que le rôle correspond à l'application (CLIENT sur mobile seulement) |
| Flutter : « Serveur injoignable » | Vérifier que le backend tourne et que l'application est bien sur le port 5000 |
| Aucune nouvelle notification | Démarrer Docker Desktop puis `docker compose up -d` |
| Toujours « estimation simple » | Lancer le service IA ; il faut aussi assez d'historique, à cette heure de la journée |
| SmartVisit indique « Service fermé » | Normal hors des horaires (lundi à vendredi, avec pause de midi) |
| Statistiques vides ou pas de ticket du jour | Réimporter la base le jour même |

Pour voir les messages Kafka :

```powershell
docker exec waitless-kafka /opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server localhost:9092 --topic notifications --from-beginning
```

## 8. Limites et perspectives

### Limites connues

- **IA :** le modèle apprend sur un petit historique **fictif** ; sa précision n'a pas été mesurée. Un client transféré reçoit l'estimation simple.
- **Notifications :** si Kafka est arrêté, l'action réussit mais la notification est perdue. Pas de notification *push* : l'application interroge le serveur.
- **Rendez-vous :** créneaux fixes, sans contrôle des disponibilités.
- **Tickets :** un client peut en avoir plusieurs en cours.
- **Web :** les pages Tickets, Rendez-vous et Paramètres de l'administrateur ne sont pas encore disponibles ; l'historique de l'agent ne montre que les transferts.
- **Mobile :** testé en mode web uniquement (pas de compilation Android).
- **Base :** schéma géré par Hibernate (`ddl-auto=update`), sans outil de migration.
- **API :** la collection de tests Postman reste à compléter.

### Perspectives

- **GPS et carte :** estimer le temps de trajet et conseiller l'heure de départ.
- **Données réelles pour l'IA :** entraîner le modèle sur l'activité d'un vrai service et mesurer son erreur.
- **DocuCheck AI :** vérifier les documents (présence, signature, cachet) avant la visite ; le modèle de données le prévoit déjà.
- **Temps réel :** remplacer le polling par WebSocket et ajouter les notifications *push*.
- **Fiabilité :** migrations de base et file d'envoi (*outbox*) pour ne perdre aucune notification.
