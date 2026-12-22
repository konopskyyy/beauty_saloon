# AGENTS.md

Project conventions for `beauty-saloon` (Spring Boot 3.4, Java 21, Gradle).

## General
- Follow the layered architecture: `domain` (entities, value objects, repository ports) ← `application` (use cases, queries, ports) ← `infrastructure` (JPA/JDBC, Spring Security, seeding) ← `userinterface` (web controllers, DTOs, CLI). Dependencies point inward: `domain` has no framework dependencies; `application` depends on `domain`; `infrastructure` implements ports from `domain`/`application`; `userinterface` calls `application` and maps DTOs/exceptions.
- Do not introduce dependencies without a clear reason.
- Keep user-facing behavior stable unless the task requires a change.

## Java / Spring
- Use constructor injection (no field injection).
- Prefer typed API contracts: Java records/DTOs instead of `Map<String, Object>` / `Map<String, String>` for responses.
- Avoid magic strings and duplicated literals; use named constants or enums when a value has domain meaning.
- Keep controllers thin; put business/read logic in components/services/queries.
- Use interfaces for ports where it clarifies boundaries (as in the health module), but avoid unnecessary abstraction.
- Use `jakarta.validation` for request validation when adding input endpoints.
- Prefer immutable data carriers (`record`) where practical.

## Testing
- Add or update tests for behavior changes.
- Use Spring Boot test slices when possible; `@SpringBootTest` is fine for small integration coverage.
- Keep tests deterministic (no real external services).

## Style / quality
- Follow Google Java Format (enforced via Spotless).
- Run `cd app && gradle test` (or `make test`) before finishing.
- Run `cd app && gradle spotlessApply` when formatting is needed.

## Frontend (current login view)
- Keep Thymeleaf templates and static JS simple and accessible.
- Avoid introducing a frontend build step unless requested.
