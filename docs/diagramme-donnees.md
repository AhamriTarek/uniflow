# Modèle de données et architecture

## Diagramme entité-relation

```mermaid
erDiagram
    ETUDIANT ||--o{ INSCRIPTION : "effectue"
    FORMATION ||--o{ INSCRIPTION : "reçoit"
    ETUDIANT {
        bigint id PK
        varchar nom
        varchar prenom
        varchar email UK
        date date_naissance
    }
    FORMATION {
        bigint id PK
        varchar titre UK
        varchar description
        int duree_heures
        int capacite_max
    }
    INSCRIPTION {
        bigint id PK
        bigint etudiant_id FK
        bigint formation_id FK
        date date_inscription
        varchar statut "EN_ATTENTE | VALIDEE | ANNULEE"
    }
```

Contrainte : le couple (etudiant_id, formation_id) est unique.

## Architecture

```mermaid
flowchart LR
    Client[Navigateur / curl / Swagger UI] -->|HTTP JSON| C[controller]
    subgraph App[Application Spring Boot - com.uniflow]
        C --> S[service]
        S --> R[repository - Spring Data JPA]
        C -.-> D[dto]
        C -.-> E[exception - RestControllerAdvice]
        R --> M[entity]
    end
    R -->|JDBC| DB[(PostgreSQL)]
    K8s[Kubernetes probes] -->|/actuator/health| App
```
