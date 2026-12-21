# Captures d'écran

Toutes les images viennent de vraies pages ou de vraies commandes lancées le 2026-12-21 (pages GitHub publiques sans connexion ; sorties de terminal rendues en images à partir de la sortie réelle de la commande). Aucune capture ne contient de mot de passe, de jeton, de Secret Kubernetes ou de fichier `.env`.

| N° | Image | Légende | Ce que la capture prouve |
|---|---|---|---|
| 01 | [01-depot.png](01-depot.png) | Page d'accueil du dépôt public AhamriTarek/uniflow | Dépôt public avec badge CI, dossiers du projet, releases |
| 02 | [02-issues.png](02-issues.png) | Backlog : issues UNIFLOW-1 à UNIFLOW-13 | Gestion de projet en tickets de type Jira (étape 0) |
| 03 | [03-pull-requests.png](03-pull-requests.png) | Pull requests fermées | Tout passe par des PR vers develop (règle 5) |
| 04 | [04-pr24-approbation.png](04-pr24-approbation.png) | PR #24 (Kubernetes) approuvée par drisselbaraka-sys | Revue de code par le coéquipier avant fusion |
| 05 | [05-pr27-conflit.png](05-pr27-conflit.png) | Commit 80d9f9f : résolution du conflit README (PR #27), via git | Conflit de fusion réel, résolu avec un commit explicite. Le premier conflit (commit 7c23680, PR #19) est visible sur la capture 12 |
| 06 | [06-branches.png](06-branches.png) | Branches du dépôt (feature/UNIFLOW-n-…) | Convention de branches liée aux tickets |
| 07 | [07-tags-releases.png](07-tags-releases.png) | Releases v0.1.0 et v0.2.0 | Livraisons de la semaine 1 et de la semaine 2 |
| 08 | [08-actions.png](08-actions.png) | Liste des runs GitHub Actions | Pipeline CI exécuté sur les PR |
| 09 | [09-ci-jobs.png](09-ci-jobs.png) | Run vert : build-test, docker, deploy-k8s | Les trois jobs du pipeline réussissent |
| 10 | [10-trivy.png](10-trivy.png) | Job docker : étapes de scan Trivy (rapport puis porte CRITICAL) | Scan de sécurité de l'image dans le pipeline (les logs détaillés demandent une connexion GitHub) |
| 11 | [11-protection.png](11-protection.png) | Protection de develop et main (sortie de gh api rendue en image) | 1 approbation et 3 vérifications CI obligatoires, pas de force-push ni de suppression |
| 12 | [12-git-log-graph.png](12-git-log-graph.png) | git log --oneline --graph --all --decorate -n 40 | Historique avec branches, fusions, tags et conflit résolu |
| 13 | [13-git-tags-branches.png](13-git-tags-branches.png) | git tag et git branch -a | Tags de version et branches |
| 14 | [14-interface.png](14-interface.png) | Interface web de l'application | Liste des étudiants et formulaire d'ajout (UNIFLOW-12) |
| 15 | [15-swagger.png](15-swagger.png) | Swagger UI | API documentée avec @Operation (UNIFLOW-7) |
| 16 | [16-actuator-health.png](16-actuator-health.png) | /actuator/health | Actuator actif avec groupes liveness et readiness |
| 17 | [17-actuator-info.png](17-actuator-info.png) | /actuator/info | Version 1.1.0 visible |
| 18 | [18-tests.png](18-tests.png) | mvn test : 47 tests, 0 échec | Tests unitaires, repositories et intégration verts (UNIFLOW-8) |
| 19 | [19-compose-ps.png](19-compose-ps.png) | docker compose ps | Services app et postgres, PostgreSQL healthy et non publié sur l'hôte |
| 20 | [20-docker-images.png](20-docker-images.png) | docker images (uniflow) | Images construites (uniflow:local, tags 1.0.0 et 1.1.0) |
| 21 | [21-persistance-compose.png](21-persistance-compose.png) | Données avant et après docker compose down puis up -d | Persistance via volume nommé (sans -v) |
| 22 | [22-kubectl-get-all.png](22-kubectl-get-all.png) | kubectl get all -n uniflow | 2 pods applicatifs, StatefulSet PostgreSQL, services |
| 23 | [23-pvc.png](23-pvc.png) | kubectl get pvc -n uniflow | PVC Bound issu du volumeClaimTemplates |
| 24 | [24-probes.png](24-probes.png) | kubectl describe deployment : stratégie et probes | RollingUpdate 0/1 et startup/readiness/liveness sur Actuator |
| 25 | [25-persistance-k8s.png](25-persistance-k8s.png) | Données présentes après suppression du pod postgres-0 | Persistance réelle sur Kubernetes |
| 26 | [26-imagepullbackoff.png](26-imagepullbackoff.png) | Pod en ImagePullBackOff (image inexistante) | Diagnostic d'un échec de déploiement ; les anciens pods restent en service |
| 27 | [27-rollout-undo.png](27-rollout-undo.png) | kubectl rollout undo puis rollout history | Retour arrière |
| 28 | [28-scale.png](28-scale.png) | Scale à 3 puis retour à 2 | Mise à l'échelle du Deployment |
| 29 | [29-rolling-update.png](29-rolling-update.png) | Mise à jour progressive vers 1.1.0 | rollout status, historique et version visible |

Les démonstrations Kubernetes (25 à 29) ont été refaites en direct pour ces captures ; le cluster a ensuite été remis dans un état propre (2 réplicas, image 1.1.0). Les captures finales (release v1.0.0, paquet GHCR, run sur main, historique final) sont fournies hors dépôt dans l'archive `uniflow-captures.zip`.
