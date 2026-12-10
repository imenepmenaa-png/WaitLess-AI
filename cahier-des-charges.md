# WaitLess AI — Cahier des charges (CLAUDE.md)

## État actuel (déjà fait)
- Dossier central `waitless-ai/` créé : `backend/` (copie du backend de waitless-flutter), `web-angular/` (copie du frontend de waitless-mines), `mobile-flutter/` (copie du frontend de waitless-flutter), `postman/`.
- Backend : package renommé en `com.mines.waitless`, TestController et règle `/api/test` supprimés, `DemoApplication` renommée `WaitlessApplication`, pom.xml en `com.mines:waitless`.
- Secrets en variables d'environnement (`DB_PASSWORD`, `JWT_SECRET`, fichier `.env` ignoré par git, `.env.example` fourni).
- MySQL : port 3307, base `waitless_ai`. CORS autorisé pour http://localhost:4200.
- Compilation Maven OK avec un JDK 21+ (JDK 25 dans `~/.jdks`). Projets originaux intacts.

## Priorité
1. Backend + transfert du client entre guichets.
2. Connexion d'Angular (ADMIN/AGENT) et de Flutter (CLIENT) au backend réel.
3. Ensuite seulement l'IA (temps d'attente d'abord, DocuCheck AI en dernier).
Prévoir dès maintenant l'architecture et le modèle de données pour ajouter l'IA facilement plus tard (service Python séparé dans `ai-service/`).

---

## Cahier des charges complet

Le projet comporte actuellement plusieurs versions développées séparément :

waitless-mines : contient le frontend Angular, déjà développé avec plusieurs interfaces et fonctionnalités visuelles.

waitless-flutter : contient une application mobile Flutter ainsi qu'un backend Spring Boot plus avancé.

L'objectif est de réunir ces développements dans une seule architecture cohérente, professionnelle, fonctionnelle et maintenable, sans perdre le travail déjà réalisé.

Décision architecturale importante

L'application doit respecter strictement la répartition suivante :

Application mobile Flutter :

Espace CLIENT exclusivement.

Toutes les fonctionnalités destinées aux citoyens doivent être accessibles depuis l'application mobile.

Application Web Angular :

Espace ADMIN.

Espace AGENT.

Aucune interface CLIENT sur la version Web.

Le frontend Angular doit donc être adapté pour supprimer l'espace Client, tandis que l'application Flutter devient l'unique interface destinée aux citoyens.

IMPORTANT : Avant toute modification, analyse soigneusement les projets existants. Ne supprime, ne remplace et ne réécris aucun développement existant sans justification. Préserve les projets originaux.

2. OBJECTIF PRINCIPAL : UNIFIER LES PROJETS

Créer une architecture centrale appelée waitless-ai organisée comme suit :

waitless-ai/
│
├── backend/
│   ├── src/
│   ├── pom.xml
│   └── ...
│
├── web-angular/
│   ├── src/
│   ├── package.json
│   └── ...
│
├── mobile-flutter/
│   ├── lib/
│   ├── pubspec.yaml
│   └── ...
│
├── ai-service/
│   └── ...
│
├── postman/
│   └── ...
│
└── README.md

Sources à utiliser :

Backend : partir du backend Spring Boot existant dans waitless-flutter, car il contient déjà une architecture métier plus avancée.

Frontend Web : conserver et intégrer le frontend Angular existant de waitless-mines.

Application mobile : conserver et intégrer l'application Flutter de waitless-flutter.

Service IA : ajouter un service Python uniquement si son utilisation est réellement nécessaire.

Postman : créer une collection complète pour tester les API.

Ne pas modifier les projets originaux. Travailler sur des copies dans le nouveau dossier central.

Avant de copier les fichiers, vérifier les chemins et l'existence des dossiers. Exclure les fichiers générés et volumineux inutiles comme node_modules, .angular, target, build et .dart_tool.

Ne jamais écraser un dossier waitless-ai déjà existant sans vérifier son contenu.

3. ANALYSE ET AUDIT AVANT IMPLÉMENTATION

Avant de commencer :

Examiner toute l'architecture Angular.

Examiner toute l'architecture Flutter.

Examiner les entités, repositories, services et controllers Spring Boot.

Examiner les configurations MySQL, JWT et CORS.

Identifier les fonctionnalités déjà implémentées.

Identifier les fonctionnalités incomplètes ou simulées.

Identifier les problèmes de sécurité.

Identifier les incohérences entre les trois applications.

Vérifier que la séparation CLIENT Mobile / ADMIN-AGENT Web est respectée.

Vérifier les fonctionnalités de circulation du citoyen entre plusieurs guichets.

Produire un rapport clair contenant :

Ce qui fonctionne réellement.

Ce qui est uniquement visuel ou simulé.

Ce qui manque.

Les corrections nécessaires.

Le plan d'implémentation proposé.

Ne pas déclarer une fonctionnalité terminée sans l'avoir testée.

4. BACKEND SPRING BOOT

Utiliser le backend existant comme base et conserver les fonctionnalités déjà développées.

Technologies :

Java 21 si compatible avec le projet existant.

Spring Boot.

Spring Security.

JWT Authentication.

BCrypt.

Spring Data JPA.

MySQL.

Maven.

Validation des données.

Gestion centralisée des exceptions.

Le backend doit être organisé en couches propres :

Entities

DTOs

Repositories

Services

Controllers

Security

Configuration

Exceptions

Mappers si nécessaires

Renommer progressivement le package générique com.example.demo en un package professionnel cohérent, par exemple com.mines.waitless, en mettant à jour toutes les déclarations, imports et références.

Supprimer les controllers de test inutiles uniquement après vérification de leur contenu et de leurs dépendances.

4.1 Gestion des utilisateurs et des rôles

Le système comporte trois rôles :

ADMIN

AGENT

CLIENT

Répartition des interfaces :

CLIENT : application Flutter uniquement.

AGENT : application Web Angular.

ADMIN : application Web Angular.

Fonctionnalités :

Inscription des clients depuis Flutter.

Connexion des clients depuis Flutter.

Connexion des agents depuis Angular.

Connexion des administrateurs depuis Angular.

Gestion du profil client depuis Flutter.

Gestion du profil agent depuis Angular.

Gestion des comptes agents par l'administrateur.

Attribution des agents aux guichets.

Contrôle d'accès selon le rôle.

Protection des routes et des API.

L'inscription publique doit permettre uniquement la création d'un compte CLIENT.

Les comptes ADMIN et AGENT doivent être créés par un administrateur ou par une procédure d'initialisation sécurisée.

Ne jamais permettre à un utilisateur de devenir ADMIN ou AGENT en modifiant simplement une requête.

Les API doivent rester communes et sécurisées pour les deux applications, avec des autorisations adaptées à chaque rôle.

4.2 Gestion des services administratifs

L'administrateur doit pouvoir :

Ajouter un service administratif.

Modifier un service.

Supprimer ou désactiver un service.

Consulter les services.

Associer des procédures à chaque service.

Les clients consultent les services depuis Flutter.

Les agents consultent les informations nécessaires à leur travail depuis Angular.

4.3 Gestion des guichets

L'administrateur doit pouvoir :

Créer un guichet.

Modifier un guichet.

Supprimer ou désactiver un guichet.

Affecter un agent à un guichet.

Consulter les guichets disponibles.

Gérer l'état du guichet : ouvert, fermé ou en pause.

Définir l'ordre ou le parcours des guichets lorsque plusieurs étapes sont nécessaires.

L'agent doit pouvoir consulter les informations de son guichet et les clients qui lui sont affectés.

4.4 Gestion des procédures administratives

L'administrateur doit pouvoir :

Créer des procédures.

Modifier les procédures.

Ajouter des étapes.

Définir les documents obligatoires.

Définir les conditions nécessaires.

Associer les procédures aux services administratifs.

Définir un parcours administratif comportant plusieurs guichets si nécessaire.

Chaque procédure doit pouvoir définir un parcours composé de plusieurs étapes.

Une étape peut être associée à un guichet ou à un type de guichet.

Le parcours doit être configurable depuis le backend et l'interface d'administration, sans être codé directement dans Flutter ou Angular.

4.5 Gestion des tickets et des files d'attente

Le client doit obligatoirement créer un compte et se connecter depuis l'application Flutter avant de prendre un ticket.

Aucun parcours de prise de ticket en mode invité.

Le client peut :

Choisir un service.

Consulter les informations du service.

Consulter les procédures.

Prendre un ticket.

Générer un numéro unique.

Consulter sa position dans la file.

Consulter le nombre de personnes devant lui.

Consulter le statut du ticket.

Suivre les différentes étapes de sa démarche.

Annuler un ticket selon les règles métier.

Consulter son historique.

Statuts possibles :

WAITING

CALLED

IN_PROGRESS

TRANSFERRED

COMPLETED

CANCELLED

MISSED

L'agent doit pouvoir :

Appeler le prochain ticket.

Commencer le traitement.

Terminer le traitement.

Signaler un ticket absent.

Consulter la file de son guichet.

Consulter les informations nécessaires sur le dossier du client.

Transférer le client vers un autre guichet.

Consulter les clients transférés vers son guichet.

4.6 NOUVELLE FONCTIONNALITÉ ESSENTIELLE : TRANSFERT DU CLIENT ENTRE LES GUICHETS

Un citoyen peut avoir besoin de passer par plusieurs guichets pour terminer une seule démarche administrative.

L'agent doit donc avoir la possibilité de transférer le client vers le guichet suivant, sans obliger le citoyen à recommencer toute sa démarche.

Exemple de scénario :

Le client prend un ticket depuis l'application Flutter pour une procédure administrative.

Le client est appelé au Guichet 1.

L'agent du Guichet 1 traite la première étape.

L'agent termine cette étape et sélectionne l'action « Transférer vers un autre guichet ».

L'agent choisit le guichet de destination, par exemple Guichet 2.

Le backend enregistre le transfert et met à jour le parcours du client.

Le client reçoit une notification dans son application mobile.

Le client voit clairement le numéro du guichet suivant et les instructions nécessaires.

Le client rejoint la file d'attente du Guichet 2.

L'agent du Guichet 2 voit le client dans sa file et peut l'appeler.

Après le traitement de toutes les étapes nécessaires, le ticket est marqué comme COMPLETED.

L'agent doit pouvoir :

Sélectionner un guichet de destination.

Ajouter un motif ou une note de transfert.

Indiquer si le transfert est obligatoire ou facultatif.

Confirmer le transfert.

Consulter l'historique des transferts.

Le système doit :

Conserver le même dossier et le même identifiant de parcours.

Éviter la création de tickets indépendants et incohérents pour chaque étape.

Enregistrer le guichet d'origine et le guichet de destination.

Enregistrer l'agent responsable du transfert.

Enregistrer la date et l'heure.

Gérer correctement la file d'attente du guichet de destination.

Éviter les doubles transferts ou les transferts simultanés incorrects.

Vérifier que le guichet de destination est actif.

Permettre de suivre l'ensemble du parcours administratif.

L'application Flutter doit afficher au client :

Le guichet actuel.

Le statut de son dossier.

L'étape actuelle.

Le prochain guichet si un transfert est effectué.

Les instructions de déplacement.

Les notifications liées au transfert.

L'application Angular doit afficher à l'agent :

Les clients présents dans sa file.

Les transferts entrants.

Les transferts sortants.

L'historique des opérations.

Prévoir les entités et relations nécessaires, par exemple TransfertGuichet ou EtapeParcours, uniquement après analyse du modèle de données existant.

4.7 Gestion des rendez-vous

Permettre au client depuis Flutter de :

Consulter les créneaux disponibles.

Réserver un rendez-vous.

Consulter ses rendez-vous.

Annuler un rendez-vous.

Modifier un rendez-vous selon les règles métier.

L'administrateur doit pouvoir gérer les horaires et les disponibilités depuis Angular.

4.8 Gestion des horaires de travail

Permettre de gérer :

Les horaires d'ouverture.

Les jours de travail.

Les pauses.

Les horaires des guichets.

Les disponibilités des agents.

L'administrateur gère ces informations depuis Angular.

4.9 Tableau de bord administrateur

Ajouter les API nécessaires pour fournir des statistiques réelles :

Nombre total de clients.

Nombre de tickets aujourd'hui.

Nombre de tickets en attente.

Nombre de tickets terminés.

Nombre de guichets actifs.

Temps moyen d'attente.

Temps moyen de traitement.

Nombre de transferts entre guichets.

Statistiques par service.

Évolution de l'affluence.

Les statistiques doivent être calculées à partir de la base de données et non de valeurs statiques.

4.10 Notifications

Prévoir un système de notifications pour :

Confirmation de prise de ticket.

Approche du tour du client.

Appel du ticket.

Confirmation ou modification d'un rendez-vous.

Annulation d'un ticket ou rendez-vous.

Transfert vers un autre guichet.

Confirmation de l'arrivée à l'étape suivante si cette fonctionnalité est retenue.

Les notifications destinées aux clients doivent être visibles dans Flutter.

Les notifications opérationnelles destinées aux agents et administrateurs doivent être visibles dans Angular.

Utiliser une solution adaptée à l'architecture existante. WebSocket ou notifications mobiles peuvent être envisagés si nécessaires.

5. INTELLIGENCE ARTIFICIELLE — WAITLESS AI

L'objectif est de proposer des fonctionnalités intelligentes qui apportent une réelle valeur au citoyen et à l'administration.

5.1 Prédiction du temps d'attente

Créer un modèle de Machine Learning avec Python et Scikit-learn.

Modèles envisageables :

Random Forest Regressor.

Gradient Boosting Regressor.

Variables possibles :

Nombre de personnes dans la file.

Nombre de guichets actifs.

Temps moyen de traitement.

Type de service.

Heure.

Jour de la semaine.

Historique des temps d'attente.

Vitesse récente de traitement.

Le système doit fournir une estimation du temps d'attente en minutes.

Exemple : temps d'attente estimé : 42 minutes.

Ne pas inventer des prédictions présentées comme réelles si le modèle n'a pas été entraîné avec des données suffisantes. Prévoir une stratégie de fallback clairement identifiée.

5.2 Prédiction de l'affluence

Créer une fonctionnalité permettant d'estimer le niveau d'affluence :

Faible.

Moyenne.

Élevée.

Très élevée.

Afficher les résultats de manière claire et compréhensible.

5.3 Simulation du nombre de guichets

Permettre de simuler l'impact de l'ouverture de guichets supplémentaires.

Exemple illustratif :

3 guichets actifs : 48 minutes estimées.

4 guichets actifs : 31 minutes estimées.

Ces valeurs sont des exemples, pas des résultats garantis.

5.4 SmartVisit AI

Ajouter une fonctionnalité intelligente permettant au citoyen de poser des questions comme :

« Dois-je venir maintenant ? »

« Quand dois-je partir ? »

« Quel est le meilleur moment pour visiter ce service ? »

Le système doit utiliser les données disponibles sur l'affluence, les files et les horaires.

Les réponses doivent être basées sur les données réelles disponibles et signaler clairement les estimations.

Cette fonctionnalité doit être accessible depuis Flutter.

5.5 VoiceDoc AI

Prévoir une fonctionnalité permettant de lire à voix haute les informations importantes des documents administratifs.

Elle pourra utiliser l'OCR pour extraire le texte, puis une solution Text-to-Speech pour le lire.

Prendre en compte le français et l'arabe lorsque les technologies choisies le permettent.

Cette fonctionnalité doit être accessible depuis Flutter.

6. NOUVELLE FONCTIONNALITÉ MOBILE : DOCUCHECK AI

Ajouter une fonctionnalité importante dans l'application Flutter :

« Vérifier mes documents avec l'IA »

Cette fonctionnalité doit aider les citoyens à vérifier leurs dossiers administratifs avant de se déplacer.

L'objectif est de réduire les déplacements inutiles causés par des documents manquants, incomplets ou illisibles.

6.1 Interface mobile

Ajouter une nouvelle section dans l'application Flutter appelée :

DocuCheck AI — Vérification intelligente des documents

L'utilisateur doit pouvoir :

Prendre une photo d'un document avec la caméra.

Importer une image depuis la galerie.

Importer un fichier PDF.

Ajouter plusieurs documents à un même dossier.

Sélectionner le service administratif concerné.

Sélectionner la procédure concernée.

Lancer l'analyse IA.

Consulter les résultats.

Consulter l'historique des analyses.

L'interface doit être moderne, simple et professionnelle, cohérente avec le design actuel de l'application.

6.2 Analyse intelligente des documents

Utiliser une solution OCR adaptée pour extraire les informations textuelles des documents.

Étudier les solutions compatibles avec les documents en français et en arabe.

Le système doit pouvoir analyser :

Carte d'identité nationale (CIN).

Extrait de naissance.

Contrats administratifs.

Formulaires.

Documents administratifs multipages.

Autres documents configurés par l'administration.

L'analyse doit vérifier :

La lisibilité générale.

La présence du texte attendu.

Les champs obligatoires.

Les informations manquantes.

Les pages manquantes lorsque cela peut être déterminé.

La présence visuelle d'une signature lorsque la procédure l'exige.

La présence visuelle d'un cachet lorsque la procédure l'exige.

Les incohérences visibles entre les informations extraites.

La qualité de l'image : floue, sombre, coupée ou inclinée.

6.3 Exemple de vérification

Exemple : un citoyen importe un contrat administratif.

Le système doit pouvoir afficher :

Texte détecté : Oui.

Document lisible : Oui.

Signature détectée visuellement : Non.

Cachet détecté visuellement : Oui.

Champs obligatoires : Complets.

Résultat : À vérifier, signature non détectée.

Autre exemple : CIN floue.

Document détecté : CIN.

Qualité de l'image : Faible.

Informations extraites : Incomplètes.

Résultat : ILLISIBLE.

Recommandation : Reprendre la photo avec un meilleur éclairage.

6.4 Résultats de l'analyse

Prévoir les statuts suivants :

CONFORME VISUELLEMENT.

INCOMPLET.

ILLISIBLE.

À VÉRIFIER.

Pour chaque résultat, afficher :

Le nom du document.

Les éléments détectés.

Les éléments manquants.

Les problèmes détectés.

Le niveau de confiance lorsque disponible.

Une explication simple.

Les recommandations pour corriger le problème.

Ne jamais afficher un résultat positif sans éléments d'analyse suffisants.

6.5 Vérification du dossier complet

Le système doit comparer les documents importés avec les documents obligatoires de la procédure choisie.

Exemple :

Procédure : Renouvellement d'un document administratif.

Documents requis :

CIN.

Extrait de naissance.

Contrat signé.

Formulaire administratif.

Documents fournis :

CIN : détectée.

Extrait de naissance : détecté.

Contrat : signature non détectée.

Formulaire : manquant.

Résultat global :

DOSSIER INCOMPLET

Éléments à corriger :

Ajouter le formulaire administratif.

Vérifier la signature du contrat.

La liste des documents requis doit être configurable depuis le backend par l'administrateur. Ne pas coder cette liste directement dans Flutter ou Angular.

6.6 Architecture technique DocuCheck AI

Étudier l'architecture la plus adaptée :

Flutter : capture, import et affichage des résultats.

Spring Boot : authentification, upload sécurisé, gestion des dossiers, procédures, résultats et historique.

Python : OCR et traitement d'image si nécessaire.

MySQL : métadonnées, résultats, historique et associations avec les procédures.

Prévoir des API REST pour :

Importer un document.

Lancer une analyse.

Consulter le résultat.

Consulter l'historique.

Associer une analyse à une procédure.

Consulter les documents obligatoires d'une procédure.

L'analyse peut être asynchrone si le traitement prend du temps.

6.7 Interface d'administration DocuCheck AI

Prévoir une interface Angular permettant aux utilisateurs autorisés de :

Configurer les documents requis par procédure.

Consulter les dossiers soumis lorsque les autorisations le permettent.

Consulter les résultats d'analyse.

Examiner les documents signalés.

Effectuer une validation humaine si nécessaire.

6.8 Sécurité et confidentialité des documents

Les documents administratifs contiennent des données personnelles sensibles.

Il faut donc :

Demander le consentement avant l'envoi.

Sécuriser le transfert des fichiers.

Contrôler les autorisations d'accès.

Ne jamais exposer les documents publiquement.

Éviter d'enregistrer les données personnelles dans les logs.

Prévoir une durée de conservation configurable.

Permettre la suppression des documents selon les règles définies.

Ne jamais utiliser les documents pour entraîner un modèle sans autorisation explicite.

Limite essentielle : DocuCheck AI effectue une vérification visuelle et technique. La détection d'une signature ou d'un cachet ne prouve pas leur authenticité, l'identité du signataire ou la validité juridique du document. Le système ne doit jamais prétendre certifier un document officiel. Les cas incertains doivent être signalés pour une vérification humaine.

7. FRONTEND WEB ANGULAR — ADMIN ET AGENT UNIQUEMENT

Conserver le frontend Angular existant de waitless-mines, mais le réorganiser conformément à la décision architecturale.

L'application Web est réservée exclusivement aux ADMINISTRATEURS et aux AGENTS.

L'espace CLIENT doit être supprimé du Web. Il doit exister uniquement dans l'application Flutter.

7.1 Suppression de l'espace Client Web

Analyser les routes, pages, composants, layouts, guards et services Angular.

Supprimer ou retirer de la navigation Web :

Dashboard Client.

Pages de prise de ticket Client.

Pages de suivi de file Client.

Pages de rendez-vous Client.

Profil Client Web.

Historique Client Web.

Toute autre interface exclusivement destinée au citoyen.

Ne pas supprimer les fonctionnalités backend correspondantes : elles restent indispensables pour l'application Flutter.

Ne pas supprimer les composants partagés ou les services utilisés par ADMIN ou AGENT.

Préserver les pages Admin et Agent et réutiliser au maximum le design existant.

Après cette modification, aucun CLIENT ne doit accéder aux espaces ADMIN ou AGENT via le Web.

7.2 Espace Administrateur Angular

L'administrateur doit disposer des interfaces suivantes :

Dashboard administrateur.

Gestion des utilisateurs.

Gestion des agents.

Gestion des services.

Gestion des procédures.

Gestion des documents requis.

Gestion des guichets.

Attribution des agents aux guichets.

Gestion des horaires.

Gestion des parcours administratifs.

Statistiques.

Gestion et consultation des analyses DocuCheck AI selon les autorisations.

7.3 Espace Agent Angular

L'agent doit disposer des interfaces suivantes :

Dashboard agent.

Informations de son guichet.

File d'attente.

Appel du prochain ticket.

Démarrage du traitement.

Clôture du traitement.

Signalement d'un client absent.

Consultation des informations nécessaires du dossier.

Transfert du client vers le guichet suivant.

Consultation des transferts entrants et sortants.

Historique des opérations.

7.4 Fonctionnalités de transfert dans l'interface Agent

Ajouter une action claire dans l'interface de traitement du ticket :

« Transférer vers un autre guichet »

Lorsqu'il clique dessus, l'agent doit pouvoir :

Consulter les guichets disponibles pour la prochaine étape.

Sélectionner le guichet de destination.

Ajouter une note si nécessaire.

Confirmer le transfert.

Voir la confirmation de l'opération.

L'interface doit ensuite actualiser la file et le statut du client.

L'agent du guichet de destination doit voir le transfert entrant dans son espace.

Le transfert doit être réalisé par le backend. Ne pas simuler cette fonctionnalité uniquement dans Angular.

7.5 Connexion avec le backend

Configurer HttpClient.

Configurer les services Angular.

Configurer les environnements.

Connecter les formulaires aux API.

Gérer les erreurs HTTP.

Gérer les états de chargement.

Gérer les tokens JWT.

Implémenter correctement les guards.

Appliquer les autorisations ADMIN et AGENT.

Remplacer progressivement les données fictives par les données provenant de MySQL via les API.

8. APPLICATION MOBILE FLUTTER — CLIENT UNIQUEMENT

L'application Flutter devient l'interface principale et exclusive des citoyens.

Conserver les écrans existants et les améliorer si nécessaire.

Toutes les fonctionnalités Client doivent être disponibles dans Flutter :

Inscription.

Connexion.

Profil.

Consultation des services.

Consultation des procédures.

Prise de ticket.

Suivi de ticket.

Suivi de la file d'attente.

Suivi du temps d'attente estimé.

Rendez-vous.

Notifications.

Historique.

SmartVisit AI.

VoiceDoc AI.

DocuCheck AI.

Suivi des transferts entre guichets.

8.1 Suivi du parcours administratif

Ajouter une interface permettant au citoyen de visualiser les étapes de sa démarche.

Exemple :

Guichet 1 : Première vérification — TERMINÉ.

Guichet 2 : Vérification du dossier — EN ATTENTE.

Guichet 3 : Validation finale — À VENIR.

Lorsque l'agent transfère le client, Flutter doit actualiser automatiquement ou à la prochaine synchronisation les informations suivantes :

Guichet actuel.

Guichet suivant.

Statut de l'étape.

Position dans la file du nouveau guichet si disponible.

Instructions éventuelles.

Notification de transfert.

Le client ne doit pas avoir besoin de reprendre un nouveau ticket pour chaque étape d'une même procédure, sauf si une règle métier clairement définie l'exige.

8.2 Connexion au backend

Connecter toutes les fonctionnalités au backend réel.

Ne pas se limiter à la connexion et à l'inscription.

Utiliser une architecture Flutter propre et maintenable.

Gérer les erreurs réseau, les états de chargement, les validations et les sessions.

9. BASE DE DONNÉES MYSQL

Analyser les entités existantes avant toute modification.

Conserver les entités métier déjà pertinentes, notamment :

Utilisateur.

Citoyen.

AgentGuichet.

Administrateur.

Organisation.

Guichet.

Service.

HoraireTravail.

Procedure.

EtapeProcedure.

Ticket.

RendezVous.

Ajouter uniquement les entités nécessaires aux nouvelles fonctionnalités.

Étudier notamment les entités éventuelles :

DocumentRequis.

DocumentAnalyse.

DossierAdministratif.

ResultatAnalyse.

Notification.

TransfertGuichet.

EtapeParcours.

Définir correctement les relations, les contraintes, les clés étrangères et les index.

Le modèle de données doit permettre de suivre le parcours d'un citoyen à travers plusieurs guichets tout en conservant l'historique complet de chaque étape.

Éviter les doublons et les relations incohérentes.

Préserver les données existantes si la base contient déjà des informations utiles.

10. SÉCURITÉ ET QUALITÉ

Effectuer un audit de sécurité :

JWT.

BCrypt.

CORS.

Validation des entrées.

Contrôle des rôles.

Protection des endpoints.

Gestion des fichiers uploadés.

Limitation des types et tailles de fichiers.

Protection contre les accès non autorisés.

Gestion des secrets.

Ne pas conserver de mots de passe ou de secrets sensibles en clair dans le dépôt Git.

Utiliser des variables d'environnement pour les informations confidentielles.

Ajouter des tests unitaires et d'intégration pour les fonctionnalités principales.

11. TESTS ET VALIDATION

Tester les fonctionnalités réelles de bout en bout.

Backend

Compilation Maven.

Connexion à MySQL.

Authentification des trois rôles.

Autorisations.

CRUD des services.

CRUD des procédures.

Gestion des guichets.

Tickets.

Transferts entre guichets.

Rendez-vous.

Statistiques.

Notifications.

Upload et analyse de documents.

Angular

Compilation.

Connexion API.

Connexion ADMIN.

Connexion AGENT.

Guards et autorisations.

Navigation selon les rôles.

Vérifier qu'aucune interface CLIENT n'est accessible sur le Web.

Gestion des erreurs.

Gestion des files d'attente.

Transfert d'un client vers un autre guichet.

Réception des transferts entrants.

Flutter

Compilation.

Inscription et connexion CLIENT.

Connexion API.

Gestion des sessions.

Prise de ticket.

Suivi de file.

Rendez-vous.

Notifications.

Suivi du parcours entre plusieurs guichets.

Réception d'une notification de transfert.

Import de documents.

DocuCheck AI

Tester au minimum :

CIN lisible.

CIN floue.

Extrait de naissance complet.

Document incomplet.

Contrat avec signature détectable.

Contrat sans signature détectable.

Présence ou absence de cachet.

PDF multipages.

Documents en français et en arabe lorsque supportés.

Documenter les limites et les erreurs de détection.

12. POSTMAN ET DOCUMENTATION

Créer une collection Postman complète organisée par modules :

Authentication.

Users.

Services.

Procedures.

Counters.

Tickets.

Queue.

Transfers.

Appointments.

Schedules.

Statistics.

Notifications.

DocuCheck AI.

Prévoir des environnements Postman avec les variables nécessaires, sans y enregistrer de secrets réels.

Créer un README professionnel contenant :

Présentation du projet.

Architecture générale.

Répartition des fonctionnalités entre Angular et Flutter.

Technologies utilisées.

Prérequis.

Installation.

Configuration MySQL.

Configuration des variables d'environnement.

Lancement du backend.

Lancement d'Angular.

Lancement de Flutter.

Lancement du service IA.

Tests API.

Comptes de démonstration sécurisés si nécessaires.

13. RÈGLES DE TRAVAIL IMPORTANTES

Je veux une implémentation sérieuse, progressive et professionnelle.

Respecte impérativement les règles suivantes :

Ne commence pas par tout réécrire.

Analyse d'abord les trois projets.

Préserve les développements existants.

Ne supprime aucun fichier sans vérifier son utilité.

Ne remplace pas les données réelles par des données fictives.

Ne crée pas de fonctionnalités uniquement visuelles en les présentant comme fonctionnelles.

N'ajoute pas de technologies inutiles.

Évite les duplications de code.

Respecte les conventions Java, Angular et Flutter.

Vérifie les chemins avant toute opération de copie ou déplacement.

Travaille dans le nouveau dossier central et laisse les projets originaux intacts.

Teste chaque module après son implémentation.

Signale clairement toute fonctionnalité impossible à réaliser avec les ressources actuelles.

Ne masque jamais une erreur de compilation ou de test.

Respecte strictement la séparation CLIENT Mobile / ADMIN-AGENT Web.

Ne supprime jamais les API Client du backend : elles sont nécessaires à Flutter.

Assure la cohérence du parcours client entre plusieurs guichets.

14. MÉTHODE D'EXÉCUTION

Travaille par phases.

PHASE 1 — AUDIT ET PLANIFICATION

Examiner les projets.

Vérifier leur structure.

Identifier les fonctionnalités réutilisables.

Identifier les problèmes.

Vérifier la séparation CLIENT Mobile / ADMIN-AGENT Web.

Examiner la gestion des tickets et des transferts entre guichets.

Proposer l'architecture finale.

Présenter un plan d'exécution détaillé.

Ne commence aucune modification importante avant de me présenter ce rapport et ce plan.

PHASE 2 — CRÉATION DE L'ARCHITECTURE UNIFIÉE

Créer le dossier central.

Copier les bons modules.

Préserver les projets originaux.

Vérifier les dépendances.

Configurer les chemins et les ports.

Vérifier que chaque application démarre.

PHASE 3 — FINALISATION DU BACKEND

Organiser le code.

Corriger les problèmes.

Compléter les API manquantes.

Finaliser la sécurité.

Finaliser les fonctionnalités métier.

Implémenter le transfert entre guichets.

Tester avec MySQL.

PHASE 4 — ADAPTATION ET CONNEXION DU FRONTEND ANGULAR

Conserver les espaces ADMIN et AGENT.

Retirer les interfaces CLIENT du Web.

Connecter les services.

Finaliser les rôles.

Ajouter les fonctionnalités de transfert dans l'espace Agent.

Tester les interfaces.

PHASE 5 — CONNEXION DE FLUTTER

Conserver l'espace Client.

Connecter les écrans.

Finaliser les fonctionnalités.

Intégrer le suivi du parcours administratif.

Intégrer DocuCheck AI.

Tester sur émulateur ou appareil.

PHASE 6 — INTÉGRATION DE L'INTELLIGENCE ARTIFICIELLE

Prédiction du temps d'attente.

Prédiction de l'affluence.

Simulation des guichets.

SmartVisit AI.

VoiceDoc AI.

DocuCheck AI.

PHASE 7 — TESTS ET LIVRAISON

Tests complets.

Correction des erreurs.

Collection Postman.

Documentation.

Rapport final.

15. PREMIÈRE ACTION ATTENDUE

Pour commencer, je veux uniquement que tu réalises la PHASE 1 — AUDIT ET PLANIFICATION.

Analyse les dossiers disponibles dans l'environnement IntelliJ.

Présente-moi :

L'architecture actuelle de chaque projet.

Les éléments à conserver.

Les éléments à améliorer.

Les éléments manquants.

Les risques de compatibilité entre les versions.

La séparation actuelle et cible entre les espaces Client, Agent et Admin.

La faisabilité du transfert d'un client entre plusieurs guichets.

Les modifications nécessaires dans le modèle de données.

L'architecture finale recommandée.

L'ordre exact des opérations.

Les dépendances et configurations nécessaires.

Les risques liés à la base de données et à la sécurité.

Une estimation réaliste de la difficulté de chaque phase.

Ne modifie aucun fichier pendant cette première phase.

Attends ma validation explicite avant de passer à la phase suivante.

Je veux un projet final réellement fonctionnel, cohérent, sécurisé, professionnel et présentable devant un jury universitaire.