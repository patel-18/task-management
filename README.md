# Task Management API

REST service for managing tasks (list, get, create, update, delete, mark complete). Built as a **Spring Boot 4** take-home: in-memory persistence, **Jakarta Validation**, **RFC 7807-style** error bodies (`ProblemDetail`), and **HTTP Basic** authentication.

**Coordinates:** `com.taskmanagement:task-management-api` · **Java:** 17+

---

### Stack

- Spring Web MVC, Validation, Security  
- Maven Wrapper (`./mvnw`)

---

### Run

```bash
./mvnw spring-boot:run
```

Application listens on **`http://localhost:8081`** unless you change `server.port`.

**Authentication:** HTTP Basic. Defaults (see `src/main/resources/application.properties`):

```
spring.security.user.name=user
spring.security.user.password=user
```

Every endpoint below requires `Authorization: Basic` (except the framework `/error` path). Use `-u user:user` with `curl`.

---

### Resource: `Task`

| JSON field     | Type   | Notes |
|----------------|--------|--------|
| `id`           | number | Set by server |
| `title`        | string | Required on create; max 200 |
| `description`  | string | Optional; stored as `""` if omitted/null |
| `due_date`     | string | Optional; `YYYY-MM-DD` |
| `status`       | string | `pending` · `in_progress` · `completed` |
| `created_at`   | string | ISO-8601 instant |
| `updated_at`   | string | ISO-8601 instant |

On **create**, only `title` is required; `status` defaults to `pending`.  
On **update** (`PUT`), send `title`, `description`, `due_date`, and `status` (`status` must be present).

---

### Endpoints

|  | Method | Path | Success |
|--|--------|------|---------|
| List | `GET` | `/tasks` | `200` + array |
| Get | `GET` | `/tasks/{id}` | `200` or `404` |
| Create | `POST` | `/tasks` | `201` + body + `Location: /tasks/{id}` |
| Update | `PUT` | `/tasks/{id}` | `200` or `404` |
| Delete | `DELETE` | `/tasks/{id}` | `204` or `404` |
| Complete | `PATCH` | `/tasks/{id}/complete` | `200` (no body on request) |

---

### Smoke requests (`curl`)

```bash
BASE=http://localhost:8081
AUTH=user:user

curl -sS -u "$AUTH" -H "Content-Type: application/json" \
  -d '{"title":"Example","due_date":"2026-06-01","status":"pending"}' \
  "$BASE/tasks"

curl -sS -u "$AUTH" "$BASE/tasks"

curl -sS -u "$AUTH" -X PATCH "$BASE/tasks/1/complete"
```

---

### Tests & artifact

```bash
./mvnw test
./mvnw package -DskipTests   # optional: skip tests for a fast jar
```

Fat JAR: `target/task-management-api-0.0.1-SNAPSHOT.jar` — run with `java -jar …` (same `application.properties` / env expectations).

---

### Documentation

Implementation and tradeoffs: **[DESIGN.md](DESIGN.md)**

---

### Repository hygiene

Do not commit production secrets. For a **public** Git remote, replace or externalise `spring.security.user.*` (environment variables, `SPRING_APPLICATION_JSON`, or an ignored `application-local.properties`).
