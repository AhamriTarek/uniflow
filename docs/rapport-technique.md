# Rapport technique — UniFlow

## 1. Choix techniques

- **Java 21 / Spring Boot 3.5 / Spring Data JPA / PostgreSQL / Maven / JUnit 5** (imposés).
- **Architecture en couches** (`entity`, `repository`, `service`, `dto`, `controller`, `exception`) : les entités JPA ne sortent jamais par l'API, les DTO portent la validation `jakarta.validation` avec des messages en français.
- **Erreurs** : un `@RestControllerAdvice` renvoie `{timestamp, status, erreur, message, chemin}` pour 400, 404, 409 et 500. Les violations d'unicité de la base sont aussi converties en 409.
- **Règle métier** : le nombre de places occupées compte les inscriptions non `ANNULEE` ; annuler libère une place.
- **Docker** : build multi-stage (Maven puis `eclipse-temurin:21-jre-jammy`), utilisateur non root (uid 10001), aucun secret dans l'image ; Compose avec réseau dédié, volume nommé, `pg_isready` et `depends_on: service_healthy`, PostgreSQL non publié sur l'hôte.
- **Kubernetes** : Deployment 2 réplicas en RollingUpdate (maxUnavailable 0 / maxSurge 1), 3 probes Actuator, initContainer qui attend PostgreSQL, `securityContext` non root avec système de fichiers en lecture seule ; PostgreSQL en StatefulSet avec `volumeClaimTemplates`.
- **CI/CD** : GitHub Actions, trois jobs. Trivy en deux passes : rapport complet non bloquant en artefact, et échec uniquement sur les CVE CRITICAL **corrigeables** (`ignore-unfixed`), pour ne pas bloquer sur des vulnérabilités sans correctif disponible.

## 2. Déroulé par semaine

| Semaine | Contenu | Livrable |
|---|---|---|
| 1 | Dépôt, backlog (13 issues UNIFLOW-n), diagrammes, CRUD des 3 entités, validation, erreurs, recherches, Swagger, interface web, conflit de fusion résolu | `v0.1.0` |
| 2 | 47 tests (Mockito, `@DataJpaTest`, MockMvc/H2), JaCoCo (~94 %), Dockerfile, Compose, démonstrations (persistance, panne PostgreSQL) | `v0.2.0` |
| 3 | Manifestes Kubernetes, démonstrations sur Minikube (persistance réelle, ImagePullBackOff, scale, mise à jour 1.1.0) | `v1.0.0` |
| 4 | Pipeline CI/CD (build-test, Trivy, GHCR, deploy-k8s sur Minikube éphémère), protection des branches, documentation, captures d'écran | `v1.0.0` (images GHCR `sha-29277ce`, `1.0.0`, `latest`) |

## 3. Problèmes rencontrés et solutions

- **Conflit de fusion** sur la section « Fonctionnalités » du README entre les branches Swagger et interface web : résolu en conservant les deux lignes (commit explicite `7c23680`).
- **Panne de la base** : avec le timeout Hikari par défaut (30 s), la sonde readiness dépassait son délai. Ajout de `spring.datasource.hikari.connection-timeout=3000` : readiness 503 rapide, liveness reste 200.
- **Test de suppression d'un étudiant inscrit** : dans un test `@Transactional`, la contrainte FK n'était pas atteinte ; ajout d'un `flush` dans le service et d'un `flush/clear` dans le test.
- **ImagePullBackOff** (image inexistante) : diagnostiqué avec `kubectl describe` ; `maxUnavailable: 0` a gardé les anciens pods en service ; `kubectl rollout undo` a rétabli la révision précédente.
- **Java 25 sur le Codespace** alors que la cible est Java 21 : le build Maven vise `java.version=21`, l'image Docker et la CI utilisent Temurin 21.

- **Scan Trivy bloquant** : le premier run a échoué sur des CVE CRITICAL corrigeables. Tomcat a été mis à jour en 10.1.63. Deux CVE Spring Framework (CVE-2026-47884 et CVE-2026-47890) n'ont de correctif que dans Spring Framework 7 (Spring Boot 4) : elles sont listées dans `.trivyignore` avec la justification, à réexaminer à chaque mise à jour.
- **Fichier de passation commité par erreur** (`SESSION_HANDOFF.md`) sur la branche de la PR #26 : retiré avec `git rm` dans un commit dédié avant la fusion, copie conservée hors dépôt.
- **Ordre des fusions** : le code de la version 1.1.0 (PR #25) a été fusionné avant le tag `v1.0.0` à cause de l'attente des approbations ; l'image `1.0.0` publiée par la CI contient donc le code 1.1.0. L'image `1.0.0` utilisée pour la démonstration de mise à jour progressive était construite avant ce changement.
- **Croix rouge sur le commit 537b61b (merge de #25)** : ses six vérifications sont « cancelled », pas « failure ». Le workflow utilise `concurrency` avec `cancel-in-progress: true` par branche ; #25 et #27 ont été fusionnées dans `develop` à 9 secondes d'intervalle (19:48:44 et 19:48:53 UTC), et le push du second merge (5c98d4c) a annulé les runs en cours du premier. Les runs de 5c98d4c, qui contient 537b61b, sont verts (push [50884518666](https://github.com/AhamriTarek/uniflow/actions/runs/50884518666) et pull_request [50884531099](https://github.com/AhamriTarek/uniflow/actions/runs/50884531099)). Aucun défaut de code. Amélioration possible : n'annuler que les runs de pull request (`cancel-in-progress: ${{ github.event_name == 'pull_request' }}`) pour que chaque fusion garde son run complet.
- **Reprise du Codespace** : Minikube et Docker Compose étaient arrêtés ; relancés sans effacer les volumes (`minikube start`, `docker compose up -d`), les données avaient survécu.
- **Paquet GHCR** : le paquet est public (pull anonyme des tags `sha-29277ce`, `1.0.0`, `latest` vérifié).

## 4. Limites

- **Revue de code** : les PR #14 à #23 (les numéros #1 à #13 sont les issues) ont été fusionnées avec seulement un commentaire de revue du développeur lui-même et, selon les cas, la CI (le workflow n'existait qu'à partir de #26) : avant l'arrivée du coéquipier, GitHub interdisait l'auto-approbation. À l'arrivée de Driss El Baraka (`drisselbaraka-sys`), les PR suivantes (#24 à #29) ont été relues et approuvées par lui, et `develop` et `main` exigent maintenant 1 approbation en plus des trois vérifications CI (`build-test`, `docker`, `deploy-k8s`). Deux PR (#22 et #23) ont été fusionnées juste avant son arrivée, par le développeur seul.
- **Secret Kubernetes** : simple base64, non chiffré au repos par défaut ; à compléter par le chiffrement etcd, RBAC strict ou un gestionnaire de secrets externe.
- **Pas d'authentification** sur l'API ; **pas de migrations** (Flyway/Liquibase) : le schéma vient de `ddl-auto=update`.
- PostgreSQL en un seul réplica : pas de haute disponibilité.
- Le Minikube de la CI valide le déploiement, pas la charge.

## 5. Livrables

- Dépôt : https://github.com/AhamriTarek/uniflow
- Releases : v0.1.0, v0.2.0, v1.0.0
- Paquet : https://github.com/AhamriTarek/uniflow/pkgs/container/uniflow
- Captures : `docs/captures/README.md`

## 6. Versions et emplacement des livrables

- **v1.0.0** est la première release posée sur `main` (Kubernetes + CI/CD). Le tag n'est ni déplacé ni supprimé.
- La PR #25 (affichage de la version 1.1.0) avait été fusionnée dans `develop` **avant** cette release : l'image `1.0.0` publiée sur GHCR contient donc déjà le code 1.1.0. Aucun tag `v1.1.0` n'a été posé.
- Les captures d'écran et ce rapport final sont sur la branche **`develop`**, pas sur `main` : https://github.com/AhamriTarek/uniflow/tree/develop/docs/captures
