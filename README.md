# optin-backend

Receivables opt-in service, built as a training project in **hexagonal architecture**
(Ports & Adapters) for a fintech domain. A merchant (CPF or CNPJ) grants a financial institution
(the grantee) an **opt-in** to view its receivables schedule; the opt-in has a validity date and
can be revoked (opt-out).

The code is AI-assisted; the architecture decisions are owned by the author and recorded as ADRs
in [`docs/adr`](docs/adr). Infrastructure lives in a separate repository,
[`registry-institution-iac`](https://github.com/fabianomathilde/registry-institution-iac).

**Status:** running on GKE Autopilot in the dev environment, deployed by GitHub Actions on every
merge to `develop`. Prod is defined but not yet applied.

## Domain rules

- Only one ACTIVE opt-in per (merchant, grantee).
- `validUntil` must be after today when granting.
- A revoked opt-in can't be revoked again or reactivated.
- An opt-in is effective on date D only if it is ACTIVE and D ≤ `validUntil`.
- Only merchants on the merchant list can grant opt-ins. Grantees must be a valid CNPJ (R11) and merchants a valid CPF or CNPJ (R12): format and check digits, alphanumeric CNPJ included.

## Architecture

```
domain/                  pure Java: OptIn, Merchant, value objects, domain exceptions
application/port/in/     use cases (create, revoke, list, check validity, register merchant)
application/port/out/    driven ports: OptInRepository, MerchantList
application/service/     use case implementations (orchestration only)
adapters/in/rest/        Spring MVC controllers + DTOs, contract in src/main/resources/optin-api.yaml
adapters/out/persistence/ PostgreSQL (Spring Data JPA, Flyway)       default profile
adapters/out/firestore/   Firestore (Google Cloud client)             profile "firestore"
config/                  Spring wiring; services are plain classes created as @Beans
```

Dependencies point inward only (adapters → application → domain). The two persistence adapters
implement the same ports and pass the same contract tests, so the storage is chosen by profile
without touching the core ([ADR 0005](docs/adr/0005-firestore-adapter.md)).

## API

OpenAPI 3.1 contract: [`src/main/resources/optin-api.yaml`](src/main/resources/optin-api.yaml).
All endpoints use HTTP Basic auth except `/actuator/health`.

| Method | Path | Purpose |
|---|---|---|
| `PUT` | `/merchants/{document}` | Create a merchant, always ACTIVE (idempotent) |
| `POST` | `/opt-ins` | Grant an opt-in |
| `GET` | `/merchants/{cnpj}/opt-ins` | Opt-ins granted by a merchant |
| `GET` | `/grantees/{cnpj}/opt-ins` | Opt-ins received by a grantee |
| `POST` | `/opt-ins/{id}/revoke` | Revoke an opt-in |
| `POST` | `/opt-ins/validity-checks` | Revoke opt-ins whose validity has ended |

Example:

```bash
curl -u "user:<password>" -X PUT http://localhost:8080/merchants/11222333000181
curl -u "user:<password>" -H 'Content-Type: application/json' -X POST http://localhost:8080/opt-ins \
  -d '{"merchant":"11222333000181","grantee":"00360305000104","frequency":"MONTHLY",
       "startDate":"2026-12-01","validUntil":"2027-06-01"}'
```

## Stack

Java 21 · Spring Boot 4.1 · PostgreSQL 17 + Flyway · Firestore (Native mode) · JUnit 5, AssertJ,
Testcontainers (PostgreSQL and the Firestore emulator) · Docker · Kustomize · GKE Autopilot ·
GitHub Actions with Workload Identity Federation (no service account keys).

## Running locally (Podman or Docker, no cloud account needed)

```bash
podman compose up -d postgres        # PostgreSQL 17
./mvnw spring-boot:run               # API on :8080; password for user "user" is printed in the log

podman compose up -d firestore       # or: the Firestore emulator, as in the cloud
SPRING_PROFILES_ACTIVE=firestore OPTIN_FIRESTORE_EMULATOR_HOST=localhost:8081 ./mvnw spring-boot:run
```

Tests (unit, web layer, and both persistence adapters against real containers):

```bash
./mvnw verify
```

With Podman, export `DOCKER_HOST` and `TESTCONTAINERS_RYUK_DISABLED=true` first; see
[`deploy/README.md`](deploy/README.md#running-locally-with-podman-no-gcp-needed).

## Delivery

```
feature branch ──PR──► develop ──► CI: verify, build, push image (tag = commit SHA)
                                    CD: deploy that digest to dev
develop ──PR──► main ──► CD: deploy to dev, then the same digest to prod after approval
```

Build once, deploy many: prod receives the exact image digest that passed dev. Manifests,
pipeline and environment setup: [`deploy/README.md`](deploy/README.md).

## Decisions

| ADR | Decision |
|---|---|
| [0001](docs/adr/0001-postgres-opt-in-table.md) | PostgreSQL schema for opt-ins |
| [0002](docs/adr/0002-input-ports-and-rest-adapter.md) | Input ports and REST adapter |
| [0003](docs/adr/0003-domain-rules.md) | Domain rules |
| [0004](docs/adr/0004-gcp-deployment.md) | Deployment on GCP with keyless CI/CD |
| [0005](docs/adr/0005-firestore-adapter.md) | Firestore as the cloud persistence adapter |
