# WaitLess AI

Gestion de files d'attente administratives. Projet universitaire (ING4 GLOPS).
Cahier des charges complet : `cahier-des-charges.md` (à lire seulement si nécessaire).

## Architecture
- `backend/` : Spring Boot 4.2, Java 21 (JAVA_HOME = ~/.jdks/openjdk-25.0.2), package `com.mines.waitless`, MySQL port 3307 base `waitless_ai`, JWT, secrets dans `.env`, API sur 8081.
- `web-angular/` : Angular 22, **ADMIN et AGENT uniquement** (aucun espace CLIENT sur le web).
- `mobile-flutter/` : Flutter, **CLIENT uniquement**. Flutter dans `C:\src\flutter\bin`, pas d'Android SDK : test sur Chrome, `flutter run -d chrome --web-port 5000`.
- `ai-service/` : Python (FastAPI + scikit-learn), plus tard.
- `postman/` : collection de tests API.

## Décisions validées
- Fonction clé : transfert du client entre guichets (même ticket = même parcours, EtapeParcours + TransfertGuichet). Client transféré prioritaire dans la nouvelle file.
- Statuts en enum anglais : WAITING, CALLED, IN_PROGRESS, TRANSFERRED, COMPLETED, CANCELLED, MISSED, plus ON_HOLD (pause hold/resume). La base ne contient aucune donnée à conserver.
- Pas de Flyway (MariaDB 10.4 de XAMPP) : schéma géré par `ddl-auto=update` (ne modifie ni clé primaire ni colonnes existantes : recréer les tables si besoin). Notifications par polling d'abord, WebSocket plus tard. Flutter en français.
- Priorité : backend + transfert + connexion Angular/Flutter. L'IA après (temps d'attente d'abord, DocuCheck en dernier), mais garder le modèle prêt pour l'IA.

## Avancement
- Phase 1 (audit) : faite.
- Phase 2 (architecture unifiée) : faite sans Flutter (backend et Angular démarrent). 
- Phase 3a (sécurité) : faite et testée (rôles JWT CLIENT/AGENT/ADMIN, DTO, validation, exceptions).
- Phase 3b (modèle de données + ADMIN initial) : faite et testée. EtapeParcours, TransfertGuichet, Notification, DocumentRequis existent mais aucune API ne les utilise encore. 
- Phase 3c-1 (API admin) : faite et testée. CRUD services, procédures (étapes, documents requis), guichets, horaires (`/api/admin/...`), comptes AGENT et affectation au guichet. DELETE = désactivation (sauf horaires). Statuts guichet OPEN/CLOSED/PAUSED (OUVERT/FERME/PAUSE acceptés en entrée). 
- Phase 3c-2 : faite et testée (22 tests). TicketService : file par guichet (POST /api/agent/next sans service), start/hold/resume/complete/missed, transfert par guichet, historique, notifications client (/api/notifications). Position calculée par id (les heures comparées en paramètre perdent les fractions de seconde avec MariaDB). 
- Phase 3c-3 : faite et testée (25 tests). Statistiques du jour (GET /api/admin/statistics, temps en minutes, null sans données) et notification TURN_APPROACHING (une seule fois, 3 personnes ou moins devant, file par service).
- Phase 4a : faite (web-angular). Connexion réelle ADMIN/AGENT, intercepteur JWT, guards par rôle, déconnexion, espace Client retiré ; build et 25 tests OK. Les pages admin/agent affichent encore des données simulées.
- Phase 4b : faite (web-angular). Identité Le Rail dans styles.scss (variables, .btn .card .badge .logo .rail), page d'accueil = connexion, menus Admin/Agent ; build et 24 tests OK. La disposition « comptoir » (carte Au guichet, transfert, file en rail) reste à faire avec les vraies données.
- Phase 4c : faite (web-angular). Pages admin branchées (services, guichets, procédures, horaires, agents, statistiques, tableau de bord) via AdminApi + EtatPage, testées avec le backend. Tickets, rendez-vous et paramètres : aucune API admin, affichés « pas encore disponible ». Pages agent encore simulées.
- Phase 5a : faite (mobile-flutter). Couche API (`services/api_client.dart`, baseUrl dans `config.dart`), connexion/inscription CLIENT seulement, session conservée, déconnexion ; CORS autorise localhost:5000 ; analyze et 4 tests OK. Les autres écrans restent simulés ; design en 5b.
- Phase 5b : faite (mobile-flutter). Identité Le Rail (`theme/rail_theme.dart`, `widgets/rail_widgets.dart`, paquet `google_fonts`), textes en français ; analyze et 4 tests OK. Données des écrans toujours simulées, marquées « Exemple ». Design mobile aligné sur `docs/design/images/exemple-mobile.png` (images dans `assets/images/`, `widgets/illustrations.dart`, robot autorisé).

## Kafka (notifications uniquement)
- `docker-compose.yml` (racine) : un broker KRaft sur localhost:9092. Backend : `spring-boot-starter-kafka`, package `com.mines.waitless.kafka`.
- TicketService → NotificationProducer (envoi après le commit) → topic `notifications` (clé = numéro du ticket) → NotificationConsumer → table `notifications`.
- API REST et entité Notification inchangées ; la notification apparaît avec un léger décalage.
- Limite : broker arrêté = l'action réussit mais la notification est perdue (erreur dans les logs, pas d'outbox). Un message relu après un arrêt brutal peut créer un doublon.
- Tests : NotificationKafkaTest (`@EmbeddedKafka`) ; les autres remplacent le producer (SynchronousNotifications) et ne démarrent pas le consumer (`src/test/resources/config/`).

## Design
L'identité visuelle validée est dans DESIGN.md (images dans docs/design/). Elle s'applique en Phase 4 (Angular) et en Phase 5 (Flutter), sans changer aucune fonctionnalité.

## Règles de code
- Suivre les concepts de `cours.document/RESUME.md` et l'architecture existante.
- Code simple et lisible, niveau étudiant ingénieur ; toujours la solution la plus simple.
- Pas de nouveau concept, librairie ou pattern sans l'expliquer et demander mon accord.
- Ne pas réécrire du code qui fonctionne ; garder les décisions validées.
- Pour chaque fonctionnalité : explication courte en français (ce que fait le code, pourquoi, comment, quel concept du cours).

## Règles
- Travailler par petites étapes et s'arrêter après chaque étape demandée avec un court rapport.
- Ne pas modifier les projets originaux (waitless-mines, waitless-flutter).
- Ne jamais présenter une fonctionnalité simulée comme fonctionnelle ; ne pas masquer les erreurs.
- Pas de secrets en clair, pas de données personnelles dans les logs.
- Réponses courtes, en français.
