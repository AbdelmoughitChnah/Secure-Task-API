# Secure Task API

An AI-assisted, educational backend portfolio project implementing a task-management REST API with Java 21, Spring Boot, Spring Security, JWT authentication and relational persistence.

## Features

- Register and authenticate with BCrypt-hashed passwords.
- Receive short-lived, signed JWT access tokens.
- Create, list, read, update and delete personal tasks.
- Prevent cross-account access using owner-scoped database queries.
- Validate request bodies and use appropriate HTTP status codes.
- Use H2 locally or PostgreSQL via environment configuration.

## Architecture

```mermaid
flowchart LR
  C[REST client] --> S[Spring Security / JWT]
  S --> A[Auth and task controllers]
  A --> R[JPA repositories]
  R --> D[(H2 or PostgreSQL)]
```

## Run locally

Requirements: Java 21 and Maven 3.9+.

```bash
mvn test
mvn spring-boot:run
```

The default database is an in-memory H2 instance; data is lost on restart. By default a random signing key is generated at startup, invalidating old tokens after restart. For persistent PostgreSQL, configure `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD` and a strong random Base64-encoded 32-byte or longer `APP_JWT_SECRET`. Never commit secrets. Restrict the API to HTTPS outside local development.

## API

| Method | Endpoint | Access |
| --- | --- | --- |
| POST | /api/auth/register | Public |
| POST | /api/auth/login | Public |
| GET, POST | /api/tasks | Bearer token |
| GET, PUT, DELETE | /api/tasks/{id} | Task owner |

Register and log in using JSON such as `{"email":"student@example.com","password":"Example-pass-123"}`. Send the returned access token in the `Authorization: Bearer <token>` header. A task body is `{"title":"Learn Spring Security","completed":false}`.

## Tests

The integration test checks authentication requirements, registration, login, validation, task CRUD and isolation between accounts. Run `mvn test` before showcasing the project. [View CI results](https://github.com/AbdelmoughitChnah/Secure-Task-API/actions).

## Status and roadmap

Initial educational implementation, generated with AI assistance and intended for hands-on review and extension. The initial GitHub Actions Maven build and integration test run passed. Production deployment and PostgreSQL integration are not yet verified. Next steps: rate limiting, database migrations, pagination, OpenAPI, refresh-token policy and PostgreSQL integration tests. Not production-ready.
