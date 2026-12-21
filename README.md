# UniFlow

[![CI](https://github.com/AhamriTarek/uniflow/actions/workflows/ci.yml/badge.svg)](https://github.com/AhamriTarek/uniflow/actions/workflows/ci.yml)

Gestion des étudiants et des formations : API REST Spring Boot 3.5 (Java 21), PostgreSQL, Docker, Kubernetes (Minikube) et CI/CD GitHub Actions. Projet final DevOps.

## Fonctionnalités

- API REST : étudiants, formations, inscriptions (CRUD complet), validation en français, erreurs JSON homogènes (400, 404, 409, 500).
- Règle métier : une inscription est refusée (409) si la formation est pleine.
- Recherches : `GET /api/etudiants?nom=`, `GET /api/etudiants?formation=`, `GET /api/formations?titre=`, `GET /api/formations/{id}/etudiants`.
- Documentation interactive de l'API : Swagger UI sur `/swagger-ui.html` (springdoc-openapi).
- Interface web simple sur `/` : liste des étudiants et formulaire d'ajout (HTML + JavaScript natif).
- Actuator : `/actuator/health` (probes liveness/readiness, la readiness inclut la base).

## Architecture

```mermaid
flowchart LR
    U[Navigateur / curl / Swagger] --> S[Service K8s uniflow :8080]
    subgraph Minikube[Namespace uniflow]
        S --> A1[Pod uniflow 1]
        S --> A2[Pod uniflow 2]
        A1 --> P[(StatefulSet postgres + PVC)]
        A2 --> P
        CM[ConfigMap] -.-> A1
        SE[Secret] -.-> A1
        SE -.-> P
    end
    GH[GitHub Actions] -->|push image| R[(GHCR)]
    R -->|image sha-commit| Minikube
```

Couches de l'application (`com.uniflow`) : `controller` → `service` → `repository` → `entity`, avec `dto` et `exception`. Voir aussi [docs/diagramme-donnees.md](docs/diagramme-donnees.md).

## Prérequis

- Docker (et Docker Compose v2)
- Pour Minikube : `minikube`, `kubectl`
- Pour compiler et tester sans Docker : JDK 21+ et Maven 3.9+

## Lancer en local avec Docker Compose

```bash
git clone https://github.com/AhamriTarek/uniflow.git && cd uniflow
cp .env.example .env            # puis remplacer CHANGER-MOI par un vrai mot de passe
docker compose up --build -d
curl http://localhost:8080/actuator/health
# Interface : http://localhost:8080/   Swagger : http://localhost:8080/swagger-ui.html
docker compose down              # les données restent dans le volume (ne pas ajouter -v)
```

## Déployer sur Minikube

```bash
minikube start --driver=docker --cpus=2 --memory=4096
docker build -t ghcr.io/ahamritarek/uniflow:1.0.0 .
minikube image load ghcr.io/ahamritarek/uniflow:1.0.0

kubectl apply -f kubernetes/namespace.yaml
kubectl create secret generic uniflow-secret -n uniflow --from-literal=POSTGRES_PASSWORD="$(openssl rand -base64 18)"
kubectl apply -f kubernetes/configmap.yaml -f kubernetes/postgres-service.yaml -f kubernetes/postgres-statefulset.yaml
kubectl rollout status statefulset/postgres -n uniflow --timeout=180s
kubectl apply -f kubernetes/deployment.yaml -f kubernetes/service.yaml
kubectl rollout status deployment/uniflow -n uniflow --timeout=300s
kubectl port-forward -n uniflow svc/uniflow 8080:8080
```

Détails (Secret, commandes utiles) : [kubernetes/README.md](kubernetes/README.md). Le fichier `kubernetes/secret.yaml` n'est qu'un exemple (`CHANGER-MOI`).

## Principaux endpoints

| Méthode | Chemin | Description |
|---|---|---|
| GET / POST | `/api/etudiants` | Lister (`?nom=`, `?formation=`) / créer (201) |
| GET / PUT / DELETE | `/api/etudiants/{id}` | Lire / modifier / supprimer (204) |
| GET / POST | `/api/formations` | Lister (`?titre=`) / créer (201) |
| GET / PUT / DELETE | `/api/formations/{id}` | Lire / modifier / supprimer (204) |
| GET | `/api/formations/{id}/etudiants` | Étudiants inscrits à la formation |
| GET / POST | `/api/inscriptions` | Lister / inscrire (409 si pleine ou doublon) |
| GET / PUT / DELETE | `/api/inscriptions/{id}` | Lire / modifier le statut / supprimer |

Exemple :

```bash
curl -X POST localhost:8080/api/etudiants -H 'Content-Type: application/json' \
  -d '{"nom":"Benali","prenom":"Amine","email":"amine@uni.dz","dateNaissance":"2001-03-12"}'
```

## Tests

```bash
mvn verify                        # tests unitaires, repositories, intégration (H2) + JaCoCo
# rapport de couverture : target/site/jacoco/index.html
```

## CI/CD

Le workflow `.github/workflows/ci.yml` enchaîne `build-test` (mvn verify, artefacts JaCoCo et Surefire), `docker` (build, scan Trivy, push GHCR `sha-<commit>` et version sur `main` et les tags `v*`) et `deploy-k8s` (Minikube éphémère, smoke tests).

## Captures d'écran

Voir [docs/captures/README.md](docs/captures/README.md) : pages GitHub, Swagger, tests, Docker et Kubernetes.

## Workflow Git

Branches `feature/UNIFLOW-<n>-<description>` → PR vers `develop` (revue par un coéquipier, CI verte) → PR `develop` vers `main`. Tickets : [docs/backlog.md](docs/backlog.md).
