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

JDK 21+, Node 24, MySQL/MariaDB sur le port 3307 (XAMPP), Flutter (mobile).

## Lancement (PowerShell)

1. Démarrer MySQL depuis le panneau XAMPP.
2. Copier `backend/.env.example` vers `backend/.env` et renseigner `JWT_SECRET` (32 caractères minimum), `ADMIN_EMAIL` et `ADMIN_PASSWORD` (compte ADMIN créé au démarrage s'il n'en existe aucun).
3. Backend, depuis `backend/` :

```powershell
$env:JAVA_HOME = "$HOME\.jdks\openjdk-25.0.2"; .\mvnw.cmd spring-boot:run
```

4. Web, depuis `web-angular/` :

```powershell
npm install; npm start
```
