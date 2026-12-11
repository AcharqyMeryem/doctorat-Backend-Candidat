# eDoctorat : plan de travail (4 personnes)

Équipe : **P1 Boutayna** · **P2 Meryem** · **P3 Nour el Houda** · **P4 Hiba**

Backend : Spring Boot 4 + MySQL + session (login formulaire ou Google).
Frontend : React (réécriture de l'ancien projet Angular `edoctorat-frontend`).

## 0. Règles communes (à lire avant de coder)

1. **Une branche par personne** : `p1-professeur` (Boutayna), `p2-candidat` (Meryem), `p3-labo` (Nour el Houda), `p4-admin` (Hiba).
   Toujours partir de `setup-base` (ou `master` une fois mergée). Pull Request vers `master`.
2. **Un seul controller : `controller/ApiController`** (demandé par le prof), découpé en 4 sections.
   Chacun écrit **seulement dans sa section**, avec 2-3 lignes par méthode qui appellent **son service** :
   P1 → `ProfesseurService`, P2 → `CandidatService`, P3 → `LaboService`, P4 → `AdminService`.
   Toute la logique métier va dans le service. Faire **Git → Pull** avant chaque push.
   Les autres fichiers partagés ci-dessous : on en discute dans le groupe avant de les modifier.
3. **Ne jamais recevoir l'id du prof / candidat depuis le frontend.** On le récupère depuis la session :
   ```java
   Professeur prof = currentUserService.getProfesseur();
   Candidat cand   = currentUserService.getCandidat();
   Laboratoire labo = currentUserService.getLaboDirige();
   Ced ced         = currentUserService.getCedDirige();
   ```
4. **Les listes renvoient `PageResult.of(liste)`** → `{count, next, previous, results}`.
5. **Erreurs** : `throw new IllegalArgumentException("message")` → 400 JSON ;
   `throw new ResponseStatusException(HttpStatus.FORBIDDEN, "message")` → 403 JSON.
6. **Délais** : `calendrierService.verifierOuvert(CalendrierService.PROPOSER_SUJET)` (ou `POSTULER`).
7. `application.properties` n'est **pas** sur GitHub : copier `application.properties.example`
   et demander les vraies valeurs au groupe (WhatsApp).

### Fichiers partagés (déjà faits dans `setup-base`)

| Fichier | Rôle |
|---|---|
| `security/CurrentUserService` | utilisateur connecté depuis la session |
| `config/WebSecurityConfig` | CORS pour React, 401 JSON, login `/api/login`, logout `/api/logout`, rôles par préfixe d'URL |
| `controller/ApiController` | LE controller unique (4 sections) + `GET /api/get-user-info/` |
| `service/ProfesseurService`, `CandidatService`, `LaboService`, `AdminService` | un service par personne (P1 a un exemple : `mesSujets`) |
| `dto/PageResult`, `dto/DtoMapper`, `dto/ProfesseurDto`, `dto/SujetDto` | formats JSON communs |
| `service/CalendrierService` | vérification des délais |
| `exception/GlobalExceptionHandler` | erreurs en JSON |
| `repository/*` | un repository par entité |

### Données de test (`config/TestDataInit`)

Créées automatiquement au premier lancement (si la base est vide). Mot de passe pour tous : `test123`.

| Compte | Rôles |
|---|---|
| prof1@test.ma | PROFESSEUR + DIRECTEUR_LABO (LIIAN) |
| prof2@test.ma, prof3@test.ma | PROFESSEUR (LIIAN) |
| prof4@test.ma | PROFESSEUR + DIRECTEUR_LABO (LSIA, externe pour LIIAN) |
| ced@test.ma | PROFESSEUR + DIRECTEUR_CED |
| pole@test.ma | DIRECTEUR_POLE |
| scolarite@test.ma | SCOLARITE |
| candidat1@test.ma, candidat2@test.ma | CANDIDAT |

+ 1 CED, 2 labos, 1 formation doctorale, 4 sujets publiés, 2 candidats avec diplômes,
calendrier ouvert (`PROPOSER_SUJET`, `POSTULER`). Pour tout recréer : `DROP DATABASE doctorat_db; CREATE DATABASE doctorat_db;` puis relancer.

### Sécurité par préfixe d'URL

| Préfixe | Rôle exigé (table `auth_group`) |
|---|---|
| `/api/public/**` | aucun |
| `/api/professeur/**` | PROFESSEUR |
| `/api/candidat/**` | CANDIDAT |
| `/api/labo/**` | DIRECTEUR_LABO |
| `/api/ced/**` | DIRECTEUR_CED |
| `/api/pole/**` | DIRECTEUR_POLE |
| `/api/scolarite/**` | SCOLARITE |

Un directeur de labo est aussi un prof : son `auth_user` doit avoir les 2 groupes
(PROFESSEUR + DIRECTEUR_LABO), et une ligne dans `professeur_professeur` avec `user_id`.

---

## 1. Backend : partage du travail

### P1 (Boutayna) : Professeur → section P1 de `ApiController` + `ProfesseurService`

| Méthode | URL | Description |
|---|---|---|
| GET | `/api/professeur/sujets` | mes sujets |
| POST | `/api/professeur/sujets` | proposer un sujet (`SujetRequest`) **si délai ouvert** |
| PUT | `/api/professeur/sujets/{id}` | modifier **avant le délai** + seulement si c'est MON sujet |
| DELETE | `/api/professeur/sujets/{id}` | supprimer (mêmes règles) |
| GET | `/api/professeur/candidats` | candidats qui ont postulé à mes sujets (`Postuler`) |
| GET | `/api/professeur/commissions` | commissions où je participe |
| GET | `/api/professeur/resultats` | résultats (`Examiner`) de mes sujets |
| GET | `/api/professeur/inscrits` | inscrits sur mes sujets (`Inscription`) |
| GET | `/api/public/formations-doctorales` | liste des formations (pour le formulaire) |
| GET | `/api/public/professeurs` | liste des profs (choix du co-directeur) |

Règles : `nombreProposer` du prof (max de sujets), co-directeur ≠ directeur.

### P2 (Meryem) : Candidat → section P2 de `ApiController` + `CandidatService`

| Méthode | URL | Description |
|---|---|---|
| GET / PUT | `/api/candidat/profil` | infos personnelles (CV, photo, CNE, CIN…) |
| GET / POST / PUT / DELETE | `/api/candidat/diplomes` | parcours (`Diplome`) |
| POST / DELETE | `/api/candidat/diplomes/{id}/annexes` | pièces jointes (`Annexe`) |
| GET | `/api/public/sujets` | sujets publiés (`publier = true`) |
| GET | `/api/candidat/postulations` | mes sujets choisis |
| POST | `/api/candidat/postulations` | choisir un sujet **si délai `POSTULER` ouvert** → devient candidat du sujet |
| DELETE | `/api/candidat/postulations/{id}` | annuler (avant délai) |
| GET | `/api/candidat/notifications` | convocations / résultats |
| POST | `/api/public/register` | créer un compte candidat (`AuthUser` + groupe CANDIDAT + `Candidat`) |

Règles : pas 2 fois le même sujet (`existsByCandidatAndSujet`), max de choix (ex : 3), profil complet avant de postuler.

### P3 (Nour el Houda) : Directeur de labo → section P3 de `ApiController` + `LaboService`

| Méthode | URL | Description |
|---|---|---|
| GET | `/api/labo/sujets` | sujets des profs de mon labo |
| GET | `/api/labo/professeurs` | profs de mon labo |
| GET | `/api/labo/candidats` | candidats des sujets de mon labo |
| GET / POST / PUT / DELETE | `/api/labo/commissions` | gestion des commissions |
| POST | `/api/labo/commissions/{id}/convoquer` | crée des `Notification` pour les candidats |
| GET / PUT | `/api/labo/examiner` | saisie **note dossier** + **note orale** + décision (PV) |
| POST | `/api/labo/examiner/valider` | valider le PV de la commission |

Règle importante (commission) :
```java
if (commission.getProfesseurs().size() < 3)
    throw new IllegalArgumentException("Une commission doit avoir au moins 3 professeurs");
boolean aUnExterne = commission.getProfesseurs().stream()
        .anyMatch(p -> !Objects.equals(p.getLaboId(), commission.getLabo().getId()));
if (!aUnExterne)
    throw new IllegalArgumentException("Il faut au moins un professeur externe au laboratoire");
```
Décisions (`Examiner.decision`) : `Liste principale`, `Liste d'attente`, `Rejeter`, `Absent`.

### P4 (Hiba) : CED / Pôle / Scolarité → section P4 de `ApiController` + `AdminService`

| Méthode | URL | Description |
|---|---|---|
| GET / PUT | `/api/pole/calendrier` | délais (`PROPOSER_SUJET`, `POSTULER`…) |
| GET | `/api/pole/sujets`, `/api/pole/candidats`, `/api/pole/commissions` | vue globale |
| POST | `/api/pole/publier-sujets` | mettre `publier = true` sur les sujets |
| POST | `/api/pole/publier-liste-principale` / `publier-liste-attente` | publier résultats + notifications |
| GET | `/api/pole/inscriptions` | inscriptions |
| GET | `/api/ced/sujets`, `/api/ced/candidats`, `/api/ced/commissions`, `/api/ced/resultats` | vue du CED (`getCedDirige()`) |
| GET | `/api/scolarite/candidats` | candidats acceptés |
| POST / PUT | `/api/scolarite/inscriptions` | valider l'inscription (`Inscription.valider`) |

Résultat = candidats avec `Examiner.decision = "Liste principale"` et `publier = true`.
P4 crée aussi un `DataInit` de test (1 prof, 1 labo, 1 CED, 1 formation, 1 candidat).

### Ordre

1. `setup-base` mergée dans `master` (tout le monde pull).
2. Les 4 travaillent en parallèle (P1 et P2 en premier car P3/P4 ont besoin de sujets et de candidatures).
3. Tester chaque endpoint avec Postman (se connecter via `POST /api/login`, Postman garde le cookie).

---

## 2. Frontend React : partage du travail (après le backend)

Stack conseillée : Vite + React + React Router + axios (`withCredentials: true`).

| | Pages (anciennes pages Angular) |
|---|---|
| **P1 Boutayna** | **Base du projet d'abord** : Vite, routes, `AuthContext` (appelle `/api/get-user-info/`), `ProtectedRoute` par rôle, layout/sidebar, client axios. Puis pages Professeur : sujets, candidats, commissions, résultats, inscrits |
| **P2 Meryem** | Candidat : profil / infos personnelles, parcours (diplômes + annexes), postuler, sujets choisis, notifications |
| **P3 Nour el Houda** | Directeur labo : sujets, commissions (formulaire avec choix des profs), candidats, présélection (notes), résultats |
| **P4 Hiba** | Pages publiques (accueil, login, inscription) + Pôle (calendrier, sujets, commissions, candidats, communiquer, inscriptions) + CED + Scolarité |

**Important : utiliser le proxy de Vite** pour que le cookie de session passe sans problème
(React sur `http://localhost:5173`, backend sur `https://localhost:8443`) :
```js
// vite.config.js
export default defineConfig({
  plugins: [react()],
  server: {
    proxy: {
      "/api":    { target: "https://localhost:8443", changeOrigin: true, secure: false },
      "/oauth2": { target: "https://localhost:8443", changeOrigin: true, secure: false },
    },
  },
});
```
Client axios commun :
```js
// src/api/client.js
import axios from "axios";
export const api = axios.create({ withCredentials: true }); // URLs relatives : "/api/..."
```
Login : `api.post("/api/login", new URLSearchParams({ username, password }))`.
Login Google : `window.location.href = "https://localhost:8443/oauth2/authorization/google"`
(après le login, le backend redirige vers `app.frontend-url`).
