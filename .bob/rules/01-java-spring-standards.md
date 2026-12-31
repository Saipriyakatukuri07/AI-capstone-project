# Java / Spring Boot standards

- Java 21, Spring Boot 3.3.x, base package `com.bookworm.store`.
- Layering: `controller` (HTTP only) -> `service` (business rules, `@Transactional`) -> `repository` (Spring Data JPA).
- Never expose JPA entities from controllers. Use request/response DTOs (Java `record`s) and a mapper.
- Constructor injection only. No field `@Autowired`. Lombok is not used; use records and plain classes.
- Validate input with Jakarta Validation on DTOs; use `@Valid` in controllers.
- Money: `BigDecimal` with scale 2, column `numeric(12,2)`. Dates: `Instant` / `LocalDate`. IDs: `Long` (identity).
- Schema is owned by Flyway (`db/migration/V1__init.sql`...). `spring.jpa.hibernate.ddl-auto=validate`. No `update`/`create`.
- Config via `application.properties` with `${ENV_VAR:default}` for DB URL, user, password, JWT secret.
- Handle errors in one `@RestControllerAdvice` returning RFC 7807 `ProblemDetail`.
- Business rules (48h cancellation, gift points, coupon, totals, delivery date) live in services and are unit tested.
- Log with SLF4J. Never log passwords, tokens, card numbers, CVV.
- Keep classes small and avoid speculative abstraction.
