# Merchant Profile Service

RESTful microservice for managing merchant identity, profile details, and lifecycle status (`PENDING`, `ACTIVE`, `SUSPENDED`, `CLOSED`) backed by PostgreSQL 17 and Flyway migrations.

---

## 1. Project Overview

The Merchant Profile Service provides versioned CRUD and paginated search endpoints under `/api/v1/merchants`:

- Server-generated `UUID` identifiers and initial `PENDING` lifecycle status
- Bean Validation (`jakarta.validation`) across all request payloads
- Optimistic locking via JPA `@Version` to prevent lost concurrent updates
- Soft deletion (`DELETE` transitions merchant `status` to `CLOSED` while keeping audit records readable)
- Database-level pagination and deterministic sorting (`created_at DESC, id ASC`)
- Standardized JSON error responses (`application/problem+json`)

---

## 2. Technology Stack

- **Language:** Java 21
- **Framework:** Quarkus `3.40.1.2`
- **REST & JSON:** Quarkus REST (`quarkus-rest-jackson`)
- **Validation:** Hibernate Validator (`quarkus-hibernate-validator`)
- **Persistence:** Hibernate ORM with Panache (`quarkus-hibernate-orm-panache`), Agroal (`quarkus-agroal`)
- **Database:** PostgreSQL 17 (`quarkus-jdbc-postgresql`)
- **Migrations:** Flyway (`quarkus-flyway`)
- **Testing:** JUnit 5 (`quarkus-junit`) and REST Assured (`rest-assured`)

---

## 3. Prerequisites

- **Java 21** (JDK 21+)
- **Docker** and **Docker Compose** (v2+)
- Maven Wrapper (`./mvnw` / `mvnw.cmd`) is included—no global Maven installation required.

---

## 4. Starting PostgreSQL

All commands below assume your working directory is `merchant-profile-service/`:

```bash
cd merchant-profile-service
docker compose up -d
```

Check container health:

```bash
docker compose ps
```

Connect with `psql` inside the running container:

```bash
docker compose exec postgres psql -U merchant_user -d merchant_db
```

Useful `psql` commands:
- `\dt` — list tables (`merchants`, `flyway_schema_history`)
- `\d merchants` — inspect columns, constraints, and indexes
- `SELECT * FROM flyway_schema_history;` — inspect applied Flyway migrations

> **Note:** Database data is persisted in the `postgres_data` Docker volume. Use `docker compose down` to stop containers while keeping data, or `docker compose down -v` only if you intentionally want to wipe the database.

---

## 5. Running the Quarkus Application

With PostgreSQL running, start Quarkus in dev mode:

```bash
./mvnw quarkus:dev
```

- API base URL: `http://localhost:8080`
- Quarkus Dev UI: `http://localhost:8080/q/dev-ui`

Datasource settings live in `src/main/resources/application.properties` (`localhost:5432/merchant_db`, user `merchant_user`).

---

## 6. Database Migrations (Flyway)

Flyway is configured with `quarkus.flyway.migrate-at-start=true` and `quarkus.flyway.locations=db/migration`, while Hibernate schema generation is disabled (`quarkus.hibernate-orm.schema-management.strategy=none`).

- Initial schema: `src/main/resources/db/migration/V1__create_merchants.sql`
  - Creates `merchants` with primary key `pk_merchants (id)` and unique constraint `uq_merchants_email (email)`
  - Creates composite pagination indexes `idx_merchants_status_created_id` and `idx_merchants_created_id`
- **Important:** Migrations run automatically on application startup (and during `@QuarkusTest`). Never edit an already-applied migration script—create a new `V2__...sql` file for future schema changes.

---

## 7. Running Automated Tests

Ensure PostgreSQL is running (`docker compose up -d`), then execute the `@QuarkusTest` suite:

```bash
./mvnw test
```

Test suites:
- `src/test/java/org/merchant/profile/resource/MerchantResourceTest.java` — end-to-end HTTP tests covering creation, duplicate email (`409`), validation errors (`400`), malformed JSON (`400`), lookup (`200`/`400`/`404`), pagination, status filtering, updates with optimistic locking (`200`/`409`), and soft deletes (`204`/`409`/`404`).
- `src/test/java/org/merchant/profile/service/MerchantServiceTest.java` — service-layer checks for UUID generation, timestamps, version increments, duplicate email, and not-found handling.

---

## 8. API Endpoint Documentation

**Base Path:** `/api/v1/merchants`  
**Media Types:** `application/json` (success), `application/problem+json` (errors)

| Operation | Method | Path | Success Status | Description |
|---|---|---|---|---|
| List merchants | `GET` | `/api/v1/merchants?status={status}&page={page}&size={size}` | `200 OK` | Returns `PageResponse<MerchantResponse>` sorted by `createdAt DESC, id ASC` (default `page=0`, `size=20`, max `100`). |
| Get merchant | `GET` | `/api/v1/merchants/{id}` | `200 OK` | Returns `MerchantResponse` for the given UUID (including `CLOSED` merchants). |
| Create merchant | `POST` | `/api/v1/merchants` | `201 Created` | Validates `CreateMerchantRequest`, generates UUID, sets `PENDING`, returns `Location` header + `MerchantResponse`. |
| Update merchant | `PUT` | `/api/v1/merchants/{id}` | `200 OK` | Validates `UpdateMerchantRequest` (including `version`), enforces email uniqueness and optimistic locking, returns `MerchantResponse`. |
| Soft delete merchant | `DELETE` | `/api/v1/merchants/{id}` | `204 No Content` | Sets `status` to `CLOSED`. Repeating `DELETE` on a `CLOSED` merchant returns `409 Conflict`. |

### Error Response Format (`application/problem+json`)

All `4xx` and `5xx` responses return:

```json
{
  "title": "Validation Failed",
  "status": 400,
  "detail": "One or more request fields failed validation",
  "instance": "/api/v1/merchants",
  "errors": [
    {
      "field": "email",
      "message": "Must be a valid email address"
    }
  ]
}
```

For full design rationale and payload examples, see [../docs/api-design.md](../docs/api-design.md).
