# MyCampus

## Réalisée par : JDIRA Siham & AIT-MOUH Imane

**Plateforme web de services universitaires** : demandes de documents administratifs, réservations de matériel et réservations de salles.

Projet de fin de module **Java Enterprise Edition (JEE)** : ENSAM Casablanca, 2<sup>e</sup> année du cycle ingénieur, filière Intelligence Artificielle et Génie Informatique. Année universitaire 2026/2027. Encadrant : Pr. Badr HIRCHOUA.

---

## Sommaire

1. [Présentation](#1-présentation)
2. [Technologies](#2-technologies)
3. [Prérequis](#3-prérequis)
4. [Installation et exécution](#4-installation-et-exécution)
5. [Comptes et premier démarrage](#5-comptes-et-premier-démarrage)
6. [Fonctionnalités par profil](#6-fonctionnalités-par-profil)
7. [Règles métier](#7-règles-métier)
8. [Architecture](#8-architecture)
9. [Modèle de données](#9-modèle-de-données)
10. [Sécurité](#10-sécurité)
11. [Interface](#11-interface)
12. [Pages et URL](#12-pages-et-url)

---

## 1. Présentation

MyCampus centralise des services universitaires habituellement réalisés manuellement :

- **les demandes de documents administratifs** (attestations, relevés, etc.) avec suivi de leur état ;
- **les réservations de matériel** ;
- **les réservations de salles**.

La plateforme permet de suivre l'avancement des demandes et de réduire les conflits de réservation. L'accès est réservé aux personnes ayant un compte : **il n'y a pas d'inscription publique**, les comptes sont créés par l'administrateur.

### Les trois profils

| Profil | Rôle dans l'application |
|---|---|
| **Étudiant** | Dépose et suit ses demandes de documents, consulte et réserve du matériel et des salles. |
| **Gestionnaire** | Traite les demandes de documents, gère le matériel et les salles, valide ou refuse les réservations, suit les pannes. |
| **Administrateur** | Gère les comptes (étudiants et gestionnaires) et les types de documents. Il ne traite pas les demandes et ne valide pas les réservations. |

Chaque profil a **sa propre interface** : un menu et une page d'accueil différents. Un profil ne voit jamais une section qu'il ne peut pas utiliser.

---

## 2. Technologies

| Domaine | Technologie |
|---|---|
| Langage | Java 17 |
| Framework | Spring Boot 4.1.2 |
| Web | Spring MVC, Thymeleaf, Thymeleaf Layout Dialect |
| Persistance | Spring Data JPA, Hibernate |
| Base de données | MySQL |
| Sécurité | Spring Security (authentification par formulaire, rôles, CSRF), BCrypt |
| Interface | HTML, CSS, Bootstrap 5.3.3 (WebJars), Thymeleaf Extras Spring Security |
| Outils | Maven (wrapper inclus), Lombok |

Aucune application front séparée, aucun service externe : une seule application Spring Boot avec Tomcat intégré.

---

## 3. Prérequis

- **JDK 17** ou supérieur
- **MySQL 8.x** (ou version compatible), démarré, avec un compte pouvant créer une base
- Un IDE avec support de Lombok (VS Code avec « Extension Pack for Java », IntelliJ IDEA ou Eclipse)
- **Maven n'a pas besoin d'être installé** : le projet contient le wrapper `mvnw` / `mvnw.cmd`

---

## 4. Installation et exécution

### 4.1 Récupérer le projet

Décompresser l'archive du projet (ou cloner le dépôt) puis ouvrir le dossier `mycampus` dans l'IDE.

### 4.2 Configurer la base de données

Le fichier `src/main/resources/application.properties` contient la configuration. **Adapter le nom d'utilisateur et le mot de passe MySQL** :

```properties
spring.application.name=mycampus

# --- MySQL ---
spring.datasource.url=jdbc:mysql://localhost:3306/mycampus_db?createDatabaseIfNotExist=true&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=VOTRE_MOT_DE_PASSE

# --- JPA / Hibernate ---
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

# --- Thymeleaf ---
spring.thymeleaf.cache=false
```

- La base **`mycampus_db` est créée automatiquement** au premier démarrage (`createDatabaseIfNotExist=true`).
- Les **tables sont créées par Hibernate** à partir des entités (`ddl-auto=update`) : aucune commande SQL n'est nécessaire.
- Si le port de MySQL n'est pas `3306`, modifier l'URL.

Création manuelle de la base (facultatif) :

```sql
CREATE DATABASE mycampus_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 4.3 Lancer l'application

Démarrer MySQL, puis au choix :

- **Depuis l'IDE** : exécuter la classe `MycampusApplication`.
- **Depuis un terminal**, à la racine du projet :

  ```bash
  # Windows
  .\mvnw.cmd spring-boot:run

  # Linux / macOS
  ./mvnw spring-boot:run
  ```

Attendre la ligne `Started MycampusApplication in ... seconds`, puis ouvrir **http://localhost:8080**.

### 4.4 Repartir d'une base vide

Arrêter l'application, puis :

```sql
DROP DATABASE IF EXISTS mycampus_db;
```

Relancer l'application : la base, les tables et le compte administrateur sont recréés.

---

## 5. Comptes et premier démarrage

Au démarrage, si **aucun compte administrateur n'existe**, l'application en crée un :

| Champ | Valeur |
|---|---|
| E-mail | `admin@mycampus.ma` |
| Mot de passe | `Admin@2026` |


Marche à suivre :

1. Se connecter avec le compte administrateur.
2. Dans **Utilisateurs**, créer des comptes **étudiants** et **gestionnaires** (avec un mot de passe initial).
3. Dans **Types de documents**, créer les documents que les étudiants pourront demander.
4. Se déconnecter et se connecter avec les autres comptes.

---

## 6. Fonctionnalités par profil

### Étudiant

- Se connecter, changer son mot de passe.
- **Déposer une demande** de document (parmi les types actifs).
- **Suivre ses demandes** : statut, dates, motif en cas de rejet ; filtrer par statut et par type de document.
- **Consulter le matériel** et sa disponibilité.
- **Réserver du matériel** sur une période (début et fin dans le futur), **suivre** ses réservations et **les annuler avant leur début**.
- **Consulter les salles**, **rechercher les salles disponibles** sur une période, **réserver une salle**, suivre ses réservations de salles et **les annuler avant leur début**.
- **Signaler une panne** sur un matériel qu'il a réservé (réservation validée). Le signalement est ensuite **validé ou refusé par le gestionnaire** ; il peut suivre son état dans « Mes signalements ».

### Gestionnaire

- Se connecter, changer son mot de passe.
- **Consulter toutes les demandes** : recherche par nom ou prénom de l'étudiant, filtres par statut et par type de document.
- **Prendre en charge** une demande, la **rejeter avec un motif obligatoire**, ou **marquer le document comme prêt**.
- **Gérer le matériel** : créer, modifier, désactiver, et basculer l'état entre `DISPONIBLE` et `INDISPONIBLE`.
- **Gérer les salles** : créer, modifier, désactiver, choisir si les réservations de la salle nécessitent une validation.
- **Valider ou refuser** les réservations de matériel et de salles en attente (**motif obligatoire en cas de refus**).
- **Traiter les signalements de panne** : valider ou refuser un signalement d'étudiant (motif obligatoire en cas de refus), signaler lui-même une panne, puis **clôturer** le signalement après réparation.

### Administrateur

- Se connecter, changer son mot de passe.
- **Gérer les comptes** : créer, modifier, désactiver. Liste séparée par profil (Tous, Administrateurs, Gestionnaires, Étudiants) avec recherche par nom, prénom ou nom complet.
- **Gérer les types de documents** : créer, modifier, désactiver, rechercher par libellé.

---

## 7. Règles métier

### 7.1 Comptes utilisateurs

- Chaque **e-mail est unique**, y compris pour les comptes désactivés.
- Les mots de passe sont **hachés avec BCrypt** ; ils ne sont jamais stockés ni affichés en clair.
- Aucune inscription publique : l'administrateur crée les comptes et attribue les rôles.
- La **désactivation est logique** (`actif = false`) : le compte est conservé pour l'historique mais ne peut plus se connecter.
- Un administrateur **ne peut pas désactiver son propre compte**.
- La désactivation d'un étudiant **annule ses réservations bloquantes non terminées**, dans la même transaction.
- Le premier administrateur est créé automatiquement au démarrage s'il n'en existe aucun.
- Le changement de mot de passe exige l'ancien mot de passe.

### 7.2 Types de documents

- Le **libellé est obligatoire et unique**.
- La désactivation est logique : un type inactif ne peut plus servir à créer une demande, mais les demandes déjà faites sont conservées.

### 7.3 Demandes administratives

Une demande porte sur **un seul type de document**. Son statut suit ce cycle :

```
SOUMISE ──► EN_COURS ──► PRETE
                    └──► REJETEE
```

| Transition | Acteur | Règle |
|---|---|---|
| (dépôt) → `SOUMISE` | Étudiant | Le type de document doit être actif. |
| `SOUMISE` → `EN_COURS` | Gestionnaire | Le premier gestionnaire est enregistré comme agent traitant. |
| `EN_COURS` → `PRETE` | Gestionnaire | La date de traitement est enregistrée. |
| `EN_COURS` → `REJETEE` | Gestionnaire | **Un motif est obligatoire** ; la date de traitement est enregistrée. |

- `PRETE` et `REJETEE` sont des **états finaux**.
- Un étudiant ne voit que **ses propres demandes**. Un gestionnaire voit toutes les demandes. L'administrateur n'a pas accès aux demandes.

### 7.4 Matériel

- Chaque matériel a un nom, une **référence unique** (y compris pour les matériels désactivés), une quantité strictement positive et un état : `DISPONIBLE`, `INDISPONIBLE` ou `EN_PANNE`.
- Le gestionnaire ne peut basculer l'état **qu'entre `DISPONIBLE` et `INDISPONIBLE`**. L'état `EN_PANNE` est posé uniquement par un signalement validé et retiré uniquement par sa clôture.
- Un matériel désactivé (`actif = false`), `INDISPONIBLE` ou `EN_PANNE` **n'est pas réservable**.
- Un matériel ne peut pas être désactivé tant qu'il a des réservations bloquantes non terminées.

### 7.5 Salles

- Chaque salle a un **nom unique**, une capacité strictement positive, une localisation, des équipements et l'indicateur `necessiteValidation`.
- Désactivation logique, refusée tant que la salle a des réservations bloquantes non terminées.

### 7.6 Réservations (matériel et salles)

Le statut suit ce cycle :

```
EN_ATTENTE ──► VALIDEE ──► ANNULEE
        ├────► REFUSEE
        └────► ANNULEE
```

| Règle | Détail |
|---|---|
| Période | La date de début est **dans le futur** et **avant** la date de fin. |
| Statuts bloquants | `EN_ATTENTE` et `VALIDEE` bloquent un créneau ou une quantité. |
| Salle | **Pas de chevauchement** de créneaux. Si `necessiteValidation = false`, la réservation est directement `VALIDEE` (sans décideur) ; sinon elle est `EN_ATTENTE`. |
| Matériel | Chaque réservation porte sur un exemplaire ; la **quantité disponible n'est jamais dépassée** (nombre maximal de réservations simultanées). |
| Décision | Seul le gestionnaire valide ou refuse. Le **motif est obligatoire pour un refus**. Le décideur et la date de décision sont enregistrés. |
| Annulation | L'étudiant annule **ses propres réservations, avant leur début**. |
| Visibilité | Un étudiant ne voit que ses propres réservations ; le gestionnaire voit toutes les réservations. L'administrateur n'a pas accès à ces pages. |

### 7.7 Signalements de panne

- Un signalement porte sur un matériel actif et `DISPONIBLE`. Un étudiant ne peut signaler que du matériel qu'il a réservé (réservation `VALIDEE`).
- **Signalement d'un étudiant** : il est créé `EN_ATTENTE` et **n'a aucun effet** tant que le gestionnaire ne l'a pas validé.
- **Signalement d'un gestionnaire** : il est directement `VALIDEE`.
- **À la validation**, dans **une seule transaction** : le matériel passe à `EN_PANNE` et ses **réservations futures sont annulées** avec un motif automatique.
- **Refus** : motif obligatoire ; le matériel n'est pas modifié.
- **Clôture** : possible uniquement sur un signalement validé ; elle enregistre le gestionnaire et la date de résolution, et le matériel redevient `DISPONIBLE`.
- Un matériel ne peut avoir **qu'un seul signalement non résolu** (`EN_ATTENTE` ou `VALIDEE`) à la fois.

---

## 8. Architecture

L'application suit une **architecture en couches** :

```
CLIENT HTTP (navigateur : HTML / CSS)
        │
        ▼
SERVEUR TOMCAT + SPRING BOOT (conteneur IoC)  ── Spring Security : connexion, rôles, CSRF
        │
        ▼
COUCHE WEB       Controller · Model · Vue Thymeleaf
        │
        ▼
COUCHE SERVICE   Interface Service ◄── classe Manager (règles métier, transactions)
        │
        ▼
COUCHE DAO       Entités JPA · Interfaces Repository · Spring Data · JPA · Hibernate · JDBC
        │
        ▼
BASE DE DONNÉES  MySQL
```

Règles de communication :

- Un **Controller** dépend d'une **interface Service**, jamais d'un Repository.
- Une classe **Manager** implémente l'interface Service et applique les **règles métier**.
- Un Manager utilise les **interfaces Repository** (`JpaRepository`).
- Les **vues** ne contiennent aucune règle métier.
- Les dépendances sont **injectées par Spring** (injection par constructeur) : aucun `new` sur un Manager ou un Repository.
- Les erreurs métier sont signalées par une `BusinessException`, attrapée par les controllers qui affichent un message lisible.

### Structure du projet

```
# Project Structure

mycampus/
├── dao
│   ├── entities
│   │   ├── enums
│   │   │   ├── EtatMateriel.java
│   │   │   ├── Role.java
│   │   │   ├── StatutDemande.java
│   │   │   ├── StatutReservation.java
│   │   │   └── StatutSignalement.java
│   │   ├── DemandeAdministrative.java
│   │   ├── Materiel.java
│   │   ├── ReservationMateriel.java
│   │   ├── ReservationSalle.java
│   │   ├── Salle.java
│   │   ├── SignalementPanne.java
│   │   ├── TypeDocument.java
│   │   └── Utilisateur.java
│   └── repositories
│       ├── DemandeRepository.java
│       ├── MaterielRepository.java
│       ├── ReservationMaterielRepository.java
│       ├── ReservationSalleRepository.java
│       ├── SalleRepository.java
│       ├── SignalementPanneRepository.java
│       ├── TypeDocumentRepository.java
│       └── UtilisateurRepository.java
├── security
│   ├── CustomUserDetailsService.java
│   └── SecurityConfig.java
├── service
│   ├── implementations
│   │   ├── DemandeManager.java
│   │   ├── MaterielManager.java
│   │   ├── ReservationMaterielManager.java
│   │   ├── ReservationSalleManager.java
│   │   ├── SalleManager.java
│   │   ├── SignalementPanneManager.java
│   │   ├── TypeDocumentManager.java
│   │   └── UtilisateurManager.java
│   ├── interfaces
│   │   ├── DemandeService.java
│   │   ├── MaterielService.java
│   │   ├── ReservationMaterielService.java
│   │   ├── ReservationSalleService.java
│   │   ├── SalleService.java
│   │   ├── SignalementPanneService.java
│   │   ├── TypeDocumentService.java
│   │   └── UtilisateurService.java
│   └── BusinessException.java
├── web
│   ├── AuthController.java
│   ├── DemandeController.java
│   ├── HomeController.java
│   ├── MaterielController.java
│   ├── ReservationMaterielController.java
│   ├── ReservationSalleController.java
│   ├── SalleController.java
│   ├── SignalementPanneController.java
│   ├── TypeDocumentController.java
│   └── UtilisateurController.java
└── MycampusApplication.java
```

---

## 9. Modèle de données

Le schéma comporte **8 tables**, créées automatiquement. Les identifiants sont des `Long` générés automatiquement. Les énumérations sont enregistrées **sous forme de texte**. Les associations sont des `@ManyToOne` unidirectionnelles, **sans suppression en cascade** : aucune donnée n'est supprimée physiquement, l'historique est conservé.

### `utilisateur`

| Colonne | Contrainte |
|---|---|
| `id` | Clé primaire, auto-incrément |
| `nom`, `prenom` | Obligatoires |
| `email` | Obligatoire, **unique** |
| `mot_de_passe` | Obligatoire, haché (BCrypt) |
| `role` | Obligatoire : `ETUDIANT`, `GESTIONNAIRE` ou `ADMIN` |
| `cne` | Facultatif |
| `actif` | Booléen, `true` par défaut |

### `type_document`

| Colonne | Contrainte |
|---|---|
| `id` | Clé primaire, auto-incrément |
| `libelle` | Obligatoire, **unique** |
| `description` | Facultative (500 caractères maximum) |
| `actif` | Booléen, `true` par défaut |

### `demande_administrative`

| Colonne | Contrainte |
|---|---|
| `id` | Clé primaire, auto-incrément |
| `date_depot` | Automatique, non modifiable |
| `statut` | `SOUMISE` (défaut), `EN_COURS`, `PRETE` ou `REJETEE` |
| `motif` | Facultatif : motif du rejet |
| `date_traitement` | Facultative : renseignée à la décision finale |
| `etudiant_id` | Clé étrangère obligatoire → `utilisateur` |
| `agent_traitant_id` | Clé étrangère facultative → `utilisateur` (gestionnaire qui a pris en charge la demande) |
| `type_document_id` | Clé étrangère obligatoire → `type_document` |

### `materiel`

| Colonne | Contrainte |
|---|---|
| `id` | Clé primaire, auto-incrément |
| `nom` | Obligatoire |
| `reference` | Obligatoire, **unique** |
| `description` | Facultative (500 caractères maximum) |
| `quantite` | Obligatoire, strictement positive |
| `etat` | `DISPONIBLE`, `EN_PANNE` ou `INDISPONIBLE` |
| `actif` | Booléen, `true` par défaut |

### `salle`

| Colonne | Contrainte |
|---|---|
| `id` | Clé primaire, auto-incrément |
| `nom` | Obligatoire, **unique** |
| `capacite` | Obligatoire, strictement positive |
| `localisation`, `equipements` | Facultatifs |
| `necessite_validation` | Booléen obligatoire |
| `actif` | Booléen, `true` par défaut |

### `reservation_materiel`

| Colonne | Contrainte |
|---|---|
| `id` | Clé primaire, auto-incrément |
| `date_debut`, `date_fin` | Obligatoires, début avant fin |
| `statut` | `EN_ATTENTE`, `VALIDEE`, `REFUSEE` ou `ANNULEE` |
| `motif` | Facultatif : obligatoire pour un refus, rempli automatiquement lors d'une annulation pour panne ou désactivation de compte |
| `date_demande` | Automatique |
| `date_decision` | Facultative : renseignée à la validation ou au refus |
| `demandeur_id` | Clé étrangère obligatoire → `utilisateur` |
| `materiel_id` | Clé étrangère obligatoire → `materiel` |
| `decideur_id` | Clé étrangère facultative → `utilisateur` (gestionnaire qui décide) |

### `reservation_salle`

| Colonne | Contrainte |
|---|---|
| `id` | Clé primaire, auto-incrément |
| `date_debut`, `date_fin` | Obligatoires, début avant fin |
| `objet` | Facultatif |
| `statut` | `EN_ATTENTE`, `VALIDEE`, `REFUSEE` ou `ANNULEE` |
| `motif` | Facultatif : obligatoire pour un refus, rempli automatiquement lors d'une annulation pour désactivation de compte |
| `date_demande` | Automatique |
| `date_decision` | Facultative (vide en cas de validation automatique) |
| `demandeur_id` | Clé étrangère obligatoire → `utilisateur` |
| `salle_id` | Clé étrangère obligatoire → `salle` |
| `decideur_id` | Clé étrangère facultative → `utilisateur` |

### `signalement_panne`

| Colonne | Contrainte |
|---|---|
| `id` | Clé primaire, auto-incrément |
| `description` | Obligatoire |
| `date_signalement` | Automatique, non modifiable |
| `resolu` | Booléen, `false` par défaut |
| `date_resolution` | Facultative : renseignée à la clôture |
| `materiel_id` | Clé étrangère obligatoire → `materiel` |
| `auteur_id` | Clé étrangère obligatoire → `utilisateur` |
| `resolu_par_id` | Clé étrangère facultative → `utilisateur` (gestionnaire qui clôture) |


---

## 10. Sécurité

### Authentification

- Connexion par **formulaire** (`/login`) avec l'**e-mail** et le mot de passe.
- `CustomUserDetailsService` charge le compte dans la table `utilisateur` ; le rôle devient une autorité `ROLE_ETUDIANT`, `ROLE_GESTIONNAIRE` ou `ROLE_ADMIN`.
- Un **compte désactivé ne peut pas se connecter**.
- Les mots de passe sont vérifiés avec **BCrypt**.
- La déconnexion se fait par un bouton (requête POST sur `/logout`).

### Autorisation

Les droits sont vérifiés **côté serveur**, à trois niveaux :

1. **Règles par URL** (`SecurityConfig`) : une adresse interdite à un profil renvoie une page « Accès non autorisé », même si l'adresse est saisie à la main.
2. **Managers** : chaque règle vérifie le rôle, le compte actif et la propriété des données (un étudiant ne peut consulter que ses propres demandes).
3. **Menus et boutons** : chaque profil ne voit que ses sections. Ce niveau est un confort, il ne remplace pas les deux précédents.

| URL | Profils autorisés |
|---|---|
| `/login`, `/error`, `/css/**`, `/webjars/**` | Public |
| `/utilisateurs/**` | Administrateur |
| `/types-document/**` | Administrateur |
| `/demandes/gestion`, `/demandes/prendre-en-charge`, `/demandes/prete`, `/demandes/rejeter` | Gestionnaire |
| `/demandes/nouvelle`, `/demandes/deposer` | Étudiant |
| `/demandes`, `/demandes/detail` | Étudiant (ses demandes), Gestionnaire |
| `/mot-de-passe`, `/` | Tout utilisateur connecté |
| `/materiels/nouveau`, `/materiels/modifier`, `/materiels/enregistrer`, `/materiels/etat`, `/materiels/desactiver` | Gestionnaire |
| `/salles/nouveau`, `/salles/modifier`, `/salles/enregistrer`, `/salles/desactiver` | Gestionnaire |
| `/reservations-materiel/gestion`, `/valider`, `/refuser` | Gestionnaire |
| `/reservations-salle/gestion`, `/valider`, `/refuser` | Gestionnaire |
| `/signalements/cloturer` | Gestionnaire |
| `/reservations-materiel/mes-reservations`, `/nouvelle`, `/reserver`, `/annuler` | Étudiant |
| `/reservations-salle/mes-reservations`, `/disponibles`, `/nouvelle`, `/reserver`, `/annuler` | Étudiant |
| `/signalements/mes-signalements` | Étudiant |
| `/materiels/**`, `/salles/**` (consultation) | Étudiant, Gestionnaire |
| `/signalements/**` (signalement et suivi) | Étudiant, Gestionnaire |

L'administrateur n'a accès à aucune de ces pages. Les règles précises sont déclarées avant les règles générales ; le Manager vérifie en plus le rôle et la propriété des données (par exemple, seul un gestionnaire peut valider ou refuser un signalement).

### Autres protections

- **CSRF** activé : tous les formulaires POST envoient un jeton de sécurité (`th:action`).
- Aucun mot de passe en clair dans la base ni dans les pages.

---

## 11. Interface

- **Template commun** (`template.html`) avec Thymeleaf Layout Dialect : bandeau, en-tête, menu et pied de page définis une seule fois ; chaque page fournit uniquement son contenu.
- **Design** de type site universitaire, en **bleu et blanc** (`static/css/style.css`, basé sur Bootstrap 5.3.3) : en-tête avec logo, menu bleu, tuiles de services sur la page d'accueil, tableaux, badges de statut, pied de page.
- **Un menu et un accueil par profil** (Étudiant, Gestionnaire, Administrateur).
- **Recherches et filtres** :
  - Utilisateurs : sections par profil + recherche par nom ou prénom ;
  - Types de documents : recherche par libellé ;
  - Gestion des demandes : recherche par nom ou prénom de l'étudiant + filtres statut et type de document ;
  - Mes demandes : filtres statut et type de document.
- Messages d'erreur lisibles : l'utilisateur ne voit jamais d'erreur technique brute (page `error.html` pour les erreurs imprévues).

---

## 12. Pages et URL

| Page | URL | Profil |
|---|---|---|
| Connexion | `GET /login` | Public |
| Accueil | `GET /` | Tous |
| Mot de passe | `GET` et `POST /mot-de-passe` | Tous |
| Liste des utilisateurs | `GET /utilisateurs?role=&q=` | Administrateur |
| Créer / modifier un compte | `GET /utilisateurs/nouveau`, `GET /utilisateurs/modifier?id=`, `POST /utilisateurs/enregistrer` | Administrateur |
| Désactiver un compte | `POST /utilisateurs/desactiver` | Administrateur |
| Liste des types de documents | `GET /types-document?q=` | Administrateur |
| Créer / modifier un type | `GET /types-document/nouveau`, `GET /types-document/modifier?id=`, `POST /types-document/enregistrer` | Administrateur |
| Désactiver un type | `POST /types-document/desactiver` | Administrateur |
| Mes demandes | `GET /demandes?statut=&typeId=` | Étudiant |
| Nouvelle demande | `GET /demandes/nouvelle`, `POST /demandes/deposer` | Étudiant |
| Détail d'une demande | `GET /demandes/detail?id=` | Étudiant (propriétaire), Gestionnaire |
| Gestion des demandes | `GET /demandes/gestion?q=&statut=&typeId=` | Gestionnaire |
| Traiter une demande | `POST /demandes/prendre-en-charge`, `/demandes/prete`, `/demandes/rejeter` | Gestionnaire |
| Liste du matériel | `GET /materiels` | Étudiant, Gestionnaire |
| Créer / modifier un matériel | `GET /materiels/nouveau`, `GET /materiels/modifier?id=`, `POST /materiels/enregistrer` | Gestionnaire |
| Changer l'état d'un matériel | `POST /materiels/etat` | Gestionnaire |
| Désactiver un matériel | `POST /materiels/desactiver` | Gestionnaire |
| Liste des salles | `GET /salles` | Étudiant, Gestionnaire |
| Créer / modifier une salle | `GET /salles/nouveau`, `GET /salles/modifier?id=`, `POST /salles/enregistrer` | Gestionnaire |
| Désactiver une salle | `POST /salles/desactiver` | Gestionnaire |
| Mes réservations de matériel | `GET /reservations-materiel/mes-reservations` | Étudiant |
| Réserver du matériel | `GET /reservations-materiel/nouvelle`, `POST /reservations-materiel/reserver` | Étudiant |
| Annuler une réservation de matériel | `POST /reservations-materiel/annuler` | Étudiant |
| Gestion des réservations de matériel | `GET /reservations-materiel/gestion?statut=`, `POST /valider`, `POST /refuser` | Gestionnaire |
| Mes réservations de salles | `GET /reservations-salle/mes-reservations` | Étudiant |
| Salles disponibles sur une période | `GET /reservations-salle/disponibles` | Étudiant |
| Réserver une salle | `GET /reservations-salle/nouvelle`, `POST /reservations-salle/reserver` | Étudiant |
| Annuler une réservation de salle | `POST /reservations-salle/annuler` | Étudiant |
| Gestion des réservations de salles | `GET /reservations-salle/gestion?statut=`, `POST /valider`, `POST /refuser` | Gestionnaire |
| Signaler une panne | `GET /signalements/nouveau`, `POST /signalements/signaler` | Étudiant, Gestionnaire |
| Mes signalements | `GET /signalements/mes-signalements` | Étudiant |
| Gestion des signalements | `GET /signalements?statut=`, `POST /signalements/valider`, `POST /signalements/refuser`, `POST /signalements/cloturer` | Gestionnaire |

Les adresses `/reservations-materiel`, `/reservations-salle` et `/signalements` redirigent automatiquement vers la page adaptée au profil connecté.
