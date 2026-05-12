# Architecture & design decisions

This document describes how the service is structured, why a few non-obvious choices were made, and what was intentionally left out of scope.

---

## 1. Context

Single deployable Spring Boot application exposing a JSON API. No external database: persistence is process-local and volatile.

---

## 2. Logical architecture

```
  Client (HTTP + Basic Auth)
           │
           ▼
  ┌────────────────────┐
  │   TaskController   │  ← Spring MVC, status codes, `@Valid`
  └─────────┬──────────┘
            │
            ▼
  ┌────────────────────┐
  │    TaskService     │  ← business rules, timestamps
  └─────────┬──────────┘
            │
            ▼
  ┌────────────────────┐
  │ TaskRepository     │  ← interface
  │ InMemoryTask…      │  ← `ConcurrentHashMap` + id sequence
  └────────────────────┘
```

**Boundary models** (`CreateTaskRequest`, `UpdateTaskRequest`, `TaskResponse`) live in `model` and are the only types serialized to/from JSON for task operations. The **domain** type `Task` is not exposed directly on the wire.

**Cross-cutting:** `GlobalExceptionHandler` centralises HTTP error mapping; `SecurityConfig` enables stateless Basic auth with CSRF disabled for API-style usage.

---

## 3. Decisions (summary)

| Topic | Choice | Rationale |
|--------|--------|-----------|
| Persistence | In-memory map | Meets brief; avoids file format and migration overhead for an exercise |
| Concurrency | `ConcurrentHashMap`, `AtomicLong` ids | Safe enough for concurrent reads/writes without a DB |
| API ↔ Java names | `@JsonProperty` on selected fields | Keeps contract explicit on DTOs without renaming all Jackson output globally |
| Errors | `ProblemDetail` + `@RestControllerAdvice` | Consistent machine-readable errors (`400` / `404`) |
| Auth | HTTP Basic + single user in properties | Satisfies “basic authentication” bonus with minimal code; not a security model for production |
| `Location` on create | Relative URI `/tasks/{id}` | Simple; clients resolve against request origin |

---

## 4. HTTP behaviour (normative for this codebase)

- **POST /tasks:** `201 Created`; response body is the created task; `Location` points to the new resource path.
- **PUT /tasks/{id}:** Full update of mutable scalar fields on the entity (title, description, due date, status).
- **PATCH /tasks/{id}/complete:** Idempotent-ish transition to `completed` plus `updated_at` refresh.
- **DELETE /tasks/{id}:** Empty body on success (`204`).

---

## 5. Non-goals (out of scope)

- Durable storage, transactions, or multi-instance consistency  
- User accounts, roles, or token-based auth  
- Pagination, filtering, sorting, or search on `GET /tasks`  
- OpenAPI document generation as a build artefact (behaviour is described in README + here)

---

## 6. Extension points

- Swap `InMemoryTaskRepository` for a JPA (or other) implementation behind `TaskRepository` without changing `TaskService` signatures.  
- Replace in-memory security with Spring Security OAuth2 Resource Server or custom filters when moving beyond a demo.  
- Add integration tests (`@SpringBootTest` + `TestRestTemplate` / WebTestClient) for full HTTP contracts; current tests focus on service logic with mocks.
