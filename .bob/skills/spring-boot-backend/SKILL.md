---
name: spring-boot-backend
description: Scaffold and implement the Spring Boot 3 / Java 21 backend from docs/openapi.yaml and the Flyway schema. Use when generating project structure, entities, repositories, services and controllers.
---

1. Create `backend/` (Maven) with `groupId com.bookworm`, `artifactId store`, Java 21, Spring Boot 3.3.x. Dependencies: web, data-jpa, validation, security, postgresql, flyway-core + flyway-database-postgresql, springdoc-openapi-starter-webmvc-ui, jjwt, test (+ spring-security-test, h2 for tests or Testcontainers).
2. `application.properties`: port 8080, `spring.datasource.url=${DB_URL:jdbc:postgresql://localhost:5432/bookworm}`, `${DB_USER:bookworm}`, `${DB_PASSWORD:bookworm}`, `spring.jpa.hibernate.ddl-auto=validate`, `spring.application.name=bookworm-store`, `jwt.secret=${JWT_SECRET:...dev-only...}`.
3. Package layout under `com.bookworm.store`: `config`, `security`, `controller`, `service`, `repository`, `entity`, `dto`, `mapper`, `exception`.
4. Implement in this order, compiling after each: entities + repositories -> auth/security -> catalog -> cart -> addresses -> orders (totals, 48h cancel, delivery date) -> payments (simulated) -> gift points -> recommendations / buy-again -> reviews / wishlist.
5. Service rules to implement exactly as in `docs/wireframe-analysis.md`. Throw typed exceptions mapped to `ProblemDetail` in a `@RestControllerAdvice`.
6. Follow `.bob/rules/01-java-spring-standards.md`. Run `mvn -f backend/pom.xml clean verify` after each step; fix before continuing.
