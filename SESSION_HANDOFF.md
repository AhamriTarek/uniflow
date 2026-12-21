# UniFlow - Session Handoff

Last verified: 2026-12-21 12:14 UTC

## Repository and current state

- Project directory: `~/uniflow`
- Remote: `https://github.com/AhamriTarek/uniflow.git`
- Current branch: `feature/UNIFLOW-11-ci-cd`
- Latest commit: `d4f35e9ff7b3b37ab45338191d7b5d55be460d82`
- Commit subject: `fix(UNIFLOW-11): Tomcat 10.1.63 (CVE critiques) et .trivyignore motivé pour les CVE Spring sans correctif en 6.2`
- Git status at verification: clean
- Local branch and `origin/feature/UNIFLOW-11-ci-cd` were at the same commit.
- `SESSION_HANDOFF.md` did not exist before this document was created.

## Project architecture

UniFlow is a Java 21 / Spring Boot application for managing:

- Students (`/api/etudiants`)
- Training courses (`/api/formations`)
- Registrations (`/api/inscriptions`)

The application uses:

- Spring MVC and REST controllers
- Spring Data JPA repositories
- Validation and centralized exception handling
- PostgreSQL in Docker and Kubernetes deployments
- H2 for tests
- Spring Boot Actuator for health and info
- springdoc/OpenAPI for Swagger UI at `/swagger-ui.html`
- A small static web interface at `/`

The source is organized in the usual Spring layers:

- `controller`
- `service`
- `repository`
- `entity`
- `dto`
- `exception`
- `config`

The Maven artifact is currently `com.uniflow:uniflow:0.1.0`, while the Kubernetes deployment manifest and the currently running local cluster use a different image tag. This version mismatch is documented below as a known issue.

## Completed work

The repository contains completed implementation and DevOps work:

- REST CRUD for students, courses, and registrations
- Validation, conflict handling, and French error responses
- JPA entities and repositories
- Unit, repository, and API integration tests
- JaCoCo reporting
- Static web interface for student listing and creation
- Swagger/OpenAPI documentation
- Spring Boot Actuator health probes
- Multi-stage, non-root Docker image using Java 21
- Docker Compose application plus PostgreSQL
- Kubernetes namespace, ConfigMap, PostgreSQL StatefulSet, headless Service, application Deployment, and ClusterIP Service
- Kubernetes rolling update and security settings
- GitHub Actions build/test, Docker build, Trivy scan, and ephemeral Minikube deployment
- GitHub Container Registry publication for eligible `main` and `v*` events

## CI/CD configuration

The workflow is `.github/workflows/ci.yml`.

Its triggers are:

- Pushes to `main` or `develop`
- Tags matching `v*`
- Pull requests targeting `main` or `develop`

It has three jobs:

1. `build-test`
   - Java 21 with Temurin
   - `mvn -B verify`
   - Uploads JaCoCo and Surefire reports

2. `docker`
   - Builds the Docker image
   - Loads it locally
   - Runs a complete Trivy report without blocking
   - Runs a blocking Trivy scan for fixable CRITICAL vulnerabilities
   - Saves the image as a one-day artifact for the deploy job
   - Publishes to GHCR only for pushes to `main` or tags matching `v*`

3. `deploy-k8s`
   - Downloads the image artifact
   - Starts an ephemeral Docker-driver Minikube
   - Loads the image into Minikube
   - Creates a random Kubernetes Secret
   - Applies namespace, ConfigMap, PostgreSQL Service/StatefulSet, application Deployment, and application Service
   - Waits for rollouts
   - Runs health and API smoke tests

Latest verified GitHub Actions run:

- Run: `50790506805`
- Result: `success`
- Event: `pull_request`
- Branch: `feature/UNIFLOW-11-ci-cd`
- Commit: `d4f35e9ff7b3b37ab45338191d7b5d55be460d82`
- `build-test`, `docker`, and `deploy-k8s` all succeeded.
- The Docker job skipped GHCR login/publication because the event was a pull request.

The workflow does not run on a direct push to `feature/UNIFLOW-11-ci-cd`, because that branch is not in the push trigger. A pull request to `main` or `develop` is the current way to exercise the workflow for this feature branch.

## Docker and local Compose

`Dockerfile`:

- Build stage: Maven 3.9 with Java 21
- Runtime stage: Java 21 JRE on Ubuntu Jammy
- Runs as UID/GID 10001
- Exposes port 8080
- Starts `/app/app.jar`

`compose.yaml`:

- `postgres:16-alpine`
- Persistent volume `uniflow_pgdata`
- Application built from the local `Dockerfile`
- Application exposed on host port 8080
- PostgreSQL health check used by Compose

The ignored local `.env` file exists in this workspace. It is not tracked and must not be committed. The tracked `.env.example` contains only placeholders.

## Kubernetes and Minikube

Kubernetes manifests are under `kubernetes/`:

- `namespace.yaml`
- `configmap.yaml`
- `secret.yaml` (example only; placeholder value)
- `postgres-service.yaml`
- `postgres-statefulset.yaml`
- `deployment.yaml`
- `service.yaml`

The application Deployment specifies:

- 2 replicas
- RollingUpdate with `maxUnavailable: 0`
- Non-root UID/GID 10001
- RuntimeDefault seccomp profile
- Read-only root filesystem with `/tmp` mounted as `emptyDir`
- Startup, readiness, and liveness probes
- PostgreSQL init-container wait

PostgreSQL uses:

- One replica
- `postgres:16-alpine`
- A 1 Gi persistent volume claim
- Readiness and liveness probes

### Observed local deployment status

At verification:

- Minikube profile `minikube` was running.
- Current kubectl context was `minikube`.
- Namespace `uniflow` was active.
- `deployment.apps/uniflow` was `2/2` ready and available.
- `statefulset.apps/postgres` was `1/1` ready.
- Both application pods and the PostgreSQL pod were `Running`.
- The PVC `donnees-postgres-0` was `Bound`.
- The application image was `ghcr.io/ahamritarek/uniflow:1.1.0`.
- Rollout status was successful.
- Health endpoint returned `{"status":"UP","groups":["liveness","readiness"]}`.
- `/api/formations` returned a valid JSON list containing the current Kubernetes test row.

This is a local Minikube deployment, not a verified production deployment. The GitHub Actions `deploy-k8s` job uses an ephemeral Minikube and does not create a persistent production environment.

## Known issues and cautions

- `kubernetes/secret.yaml` contains only the placeholder `CHANGER-MOI`. Never apply it as a real Secret.
- A real Kubernetes Secret must be created in the cluster. The workflow creates one with a random value.
- Kubernetes Secrets are base64-encoded, not encrypted. Restrict access with RBAC and consider EncryptionConfiguration, KMS, Sealed Secrets, or an external secret manager for stronger protection.
- `README.md` still says “À compléter” for local launch instructions.
- Maven artifact version is `0.1.0`, while `kubernetes/deployment.yaml` uses image tag `1.0.0`, and the observed local cluster uses `1.1.0`.
- The Kubernetes README example uses image tag `1.0.0`; the CI workflow replaces the image tag dynamically for its ephemeral deployment.
- Direct pushes to `feature/UNIFLOW-11-ci-cd` do not trigger the current workflow.
- The Trivy workflow has a full report that does not block, plus a blocking scan for fixable CRITICAL vulnerabilities.
- `.trivyignore` documents two Spring CVEs that have no fix in the Spring 6.2 branch used by Spring Boot 3.5. They should be re-evaluated on Spring Boot upgrades.
- No production deployment or production database status was verified.

## Remaining tasks

- Review and merge the feature branch through a pull request to `develop` or `main`.
- Decide whether direct feature-branch CI should be enabled; currently only PR/main/develop/tag events trigger it.
- Align Maven, Docker/Kubernetes image, and release versioning.
- Complete the README local launch instructions.
- Re-evaluate the ignored Trivy CVEs when upgrading Spring Boot.
- Decide on a production secret-management and RBAC strategy.
- Verify a production deployment separately if one is required.

## Exact commands to resume tomorrow

Run from the project directory:

```bash
cd ~/uniflow
git status
git switch feature/UNIFLOW-11-ci-cd
git pull --ff-only origin feature/UNIFLOW-11-ci-cd
git --no-pager log -1 --oneline
git remote -v
```

Run the Maven tests/build:

```bash
cd ~/uniflow
mvn -B verify
```

Run the application with Docker Compose:

```bash
cd ~/uniflow
docker compose config
docker compose up --build -d
curl -fsS http://localhost:8080/actuator/health
curl -fsS http://localhost:8080/api/formations
docker compose ps
```

Stop Compose without deleting the PostgreSQL volume:

```bash
cd ~/uniflow
docker compose down
```

Inspect the existing local Minikube deployment:

```bash
cd ~/uniflow
minikube status
kubectl config use-context minikube
kubectl get deploy,statefulset,pods,svc,pvc -n uniflow
kubectl rollout status deployment/uniflow -n uniflow --timeout=30s
kubectl rollout status statefulset/postgres -n uniflow --timeout=30s
```

Port-forward and smoke-test the existing deployment:

```bash
cd ~/uniflow
kubectl port-forward -n uniflow svc/uniflow 8080:8080
```

In another terminal:

```bash
curl -fsS http://localhost:8080/actuator/health
curl -fsS http://localhost:8080/api/formations
```

For a fresh local Kubernetes deployment, use a deliberately chosen local image tag and create the real Secret only if it does not already exist:

```bash
cd ~/uniflow
minikube start --driver=docker --cpus=2 --memory=4096
docker build -t ghcr.io/ahamritarek/uniflow:local .
minikube image load ghcr.io/ahamritarek/uniflow:local

kubectl apply -f kubernetes/namespace.yaml
kubectl get secret uniflow-secret -n uniflow >/dev/null 2>&1 ||
  kubectl create secret generic uniflow-secret -n uniflow \
    --from-literal=POSTGRES_PASSWORD="$(openssl rand -hex 16)"

kubectl apply -f kubernetes/configmap.yaml \
  -f kubernetes/postgres-service.yaml \
  -f kubernetes/postgres-statefulset.yaml
kubectl rollout status statefulset/postgres -n uniflow --timeout=180s

sed 's#image: ghcr.io/ahamritarek/uniflow:.*#image: ghcr.io/ahamritarek/uniflow:local#' \
  kubernetes/deployment.yaml | kubectl apply -f -
kubectl apply -f kubernetes/service.yaml
kubectl rollout status deployment/uniflow -n uniflow --timeout=300s
```

Do not apply `kubernetes/secret.yaml`; it is an example with a placeholder value.

To inspect the latest GitHub Actions result:

```bash
cd ~/uniflow
gh run list --repo AhamriTarek/uniflow \
  --branch feature/UNIFLOW-11-ci-cd --limit 10
gh run view 50790506805 --repo AhamriTarek/uniflow
```
