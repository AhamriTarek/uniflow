# Déploiement Kubernetes (Minikube)

| Fichier | Rôle |
|---|---|
| `namespace.yaml` | Namespace `uniflow` |
| `configmap.yaml` | Configuration non secrète (nom de base, utilisateur, URL JDBC) |
| `secret.yaml` | **Exemple** de Secret (valeur `CHANGER-MOI`), à ne pas utiliser tel quel |
| `postgres-service.yaml` | Service headless `postgres` |
| `postgres-statefulset.yaml` | PostgreSQL avec `volumeClaimTemplates` (1 Gi, stockage persistant) |
| `deployment.yaml` | Application : 2 réplicas, RollingUpdate (maxUnavailable 0, maxSurge 1), 3 probes Actuator, initContainer qui attend PostgreSQL, non root |
| `service.yaml` | Service ClusterIP `uniflow` (port 8080) |

## Créer le vrai Secret (sans le versionner)

Ne pas appliquer `secret.yaml`. Créer le Secret directement dans le cluster :

```bash
kubectl apply -f kubernetes/namespace.yaml
kubectl create secret generic uniflow-secret -n uniflow \
  --from-literal=POSTGRES_PASSWORD="$(openssl rand -base64 18)"
```

> Un Secret Kubernetes n'est **qu'encodé en base64, pas chiffré** : toute personne qui peut lire le Secret
> (`kubectl get secret -o yaml`) peut le décoder. Il n'est pas chiffré au repos par défaut dans etcd
> (il faut activer l'EncryptionConfiguration ou utiliser un KMS / Sealed Secrets / un gestionnaire externe),
> et l'accès doit être limité par RBAC.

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

kubectl port-forward -n uniflow svc/uniflow 8080:8080   # puis http://localhost:8080/swagger-ui.html
```

## Commandes utiles

```bash
kubectl get pods,svc,deploy,statefulset,pvc -n uniflow
kubectl scale deployment/uniflow -n uniflow --replicas=3
kubectl rollout history deployment/uniflow -n uniflow
kubectl rollout undo deployment/uniflow -n uniflow
```
