# WaitLess AI

Gestion de files d'attente administratives.

| Dossier | Rôle |
|---|---|
| `backend/` | API Spring Boot (port 8081) |
| `web-angular/` | Web ADMIN et AGENT (port 4200) |
| `mobile-flutter/` | Mobile CLIENT |
| `ai-service/` | IA (à venir) |
| `postman/` | Tests API |

## Prérequis

JDK 21+, Node 24, MySQL/MariaDB sur le port 3307 (XAMPP), Docker Desktop (Kafka), Flutter (mobile).

## Lancement (PowerShell)

1. Démarrer MySQL depuis le panneau XAMPP, puis Kafka depuis la racine (voir [Kafka](#kafka)) :

```powershell
docker compose up -d
```

2. Copier `backend/.env.example` vers `backend/.env` et renseigner `JWT_SECRET` (32 caractères minimum), `ADMIN_EMAIL` et `ADMIN_PASSWORD` (compte ADMIN créé au démarrage s'il n'en existe aucun).
3. Backend, depuis `backend/` :

```powershell
$env:JAVA_HOME = "$HOME\.jdks\openjdk-25.0.2"; .\mvnw.cmd spring-boot:run
```

4. Web, depuis `web-angular/` :

```powershell
npm install; npm start
```

## Base de démonstration

[database/waitless_ai.sql](database/waitless_ai.sql) crée la base `waitless_ai` (MariaDB 10.4), ses tables et des données fictives : Service des Mines – Tunis, 5 services, 6 démarches, 5 guichets, tickets du jour, historique, rendez-vous et notifications.

**Attention : l'import supprime les données déjà présentes dans ces tables.** Arrêter le backend, puis phpMyAdmin > « Importer » > choisir le fichier. Les tickets « du jour » sont datés de l'import : importer le jour de la démonstration.

| Rôle | Email | Mot de passe |
|---|---|---|
| ADMIN (web) | `hichem.trabelsi@mines-tunis.example` | `Admin@Mines2026` |
| AGENT (web, guichet 1) | `sonia.benamor@mines-tunis.example` | `Agent@Mines2026` |
| AGENT (web, guichet 2) | `walid.gharbi@mines-tunis.example` | `Agent@Mines2026` |
| AGENT (web, guichet 3) | `nadia.jlassi@mines-tunis.example` | `Agent@Mines2026` |
| AGENT (web, guichet 4) | `mehdi.chaabane@mines-tunis.example` | `Agent@Mines2026` |
| AGENT (web, guichet 5) | `rim.mansouri@mines-tunis.example` | `Agent@Mines2026` |
| CLIENT (mobile) | `yasmine.bensalah@courriel.example` | `Client@Mines2026` |
| CLIENT (mobile) | `ahmed.khelifi@courriel.example` | `Client@Mines2026` |
| CLIENT (mobile) | `mariem.bouazizi@courriel.example` | `Client@Mines2026` |
| CLIENT (mobile) | `sami.dridi@courriel.example` | `Client@Mines2026` |
| CLIENT (mobile) | `ines.hamdi@courriel.example` | `Client@Mines2026` |
| CLIENT (mobile) | `oussama.mejri@courriel.example` | `Client@Mines2026` |
| CLIENT (mobile) | `salma.ayari@courriel.example` | `Client@Mines2026` |
| CLIENT (mobile) | `fares.zouari@courriel.example` | `Client@Mines2026` |
| CLIENT (mobile) | `amira.sassi@courriel.example` | `Client@Mines2026` |
| CLIENT (mobile) | `khalil.ferchichi@courriel.example` | `Client@Mines2026` |

Pour la démonstration : `yasmine.bensalah` a un ticket transféré au guichet 5, `khalil.ferchichi` n’a aucun ticket en cours, et les guichets 3 et 5 sont libres pour appeler le client suivant.

Comptes de démonstration uniquement. Avec cette base, le compte `ADMIN_EMAIL` du `.env` n’est pas créé, puisqu’un ADMIN existe déjà.

## Kafka

Kafka sert uniquement aux notifications :

`TicketService` → `NotificationProducer` → topic `notifications` → `NotificationConsumer` → MySQL

- Le broker (KRaft, sans ZooKeeper) écoute sur `localhost:9092` (variable `KAFKA_BOOTSTRAP_SERVERS` pour changer).
- Sans broker, le backend démarre et les tickets fonctionnent, mais les notifications sont perdues.
- Les tests utilisent un broker embarqué : Docker n'est pas nécessaire.

Voir les messages du topic :

```powershell
docker exec waitless-kafka /opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server localhost:9092 --topic notifications --from-beginning
```

Arrêter Kafka (les messages du conteneur sont supprimés) :

```powershell
docker compose down
```
