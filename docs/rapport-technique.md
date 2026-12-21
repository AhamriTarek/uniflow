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
| 4 | Pipeline CI/CD, GHCR, protection des branches, documentation | voir releases |

## 3. Problèmes rencontrés et solutions

- **Conflit de fusion** sur la section « Fonctionnalités » du README entre les branches Swagger et interface web : résolu en conservant les deux lignes (commit explicite `7c23680`).
- **Panne de la base** : avec le timeout Hikari par défaut (30 s), la sonde readiness dépassait son délai. Ajout de `spring.datasource.hikari.connection-timeout=3000` : readiness 503 rapide, liveness reste 200.
- **Test de suppression d'un étudiant inscrit** : dans un test `@Transactional`, la contrainte FK n'était pas atteinte ; ajout d'un `flush` dans le service et d'un `flush/clear` dans le test.
- **ImagePullBackOff** (image inexistante) : diagnostiqué avec `kubectl describe` ; `maxUnavailable: 0` a gardé les anciens pods en service ; `kubectl rollout undo` a rétabli la révision précédente.
- **Java 25 sur le Codespace** alors que la cible est Java 21 : le build Maven vise `java.version=21`, l'image Docker et la CI utilisent Temurin 21.

## 4. Limites

- **Revue de code** : les PR #14 à #23 ont été fusionnées avec seulement la CI et un commentaire de revue du développeur lui-même (seul au départ). À l'arrivée du coéquipier Driss El Baraka (`drisselbaraka-sys`), les PR suivantes ont été relues et approuvées par lui, et les branches `develop` et `main` exigent désormais 1 approbation en plus de la CI.
- **Secret Kubernetes** : simple base64, non chiffré au repos par défaut ; à compléter par le chiffrement etcd, RBAC strict ou un gestionnaire de secrets externe.
- **Pas d'authentification** sur l'API ; **pas de migrations** (Flyway/Liquibase) : le schéma vient de `ddl-auto=update`.
- PostgreSQL en un seul réplica : pas de haute disponibilité.
- Le Minikube de la CI valide le déploiement, pas la charge.
