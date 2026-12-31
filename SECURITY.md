# Security policy

## Reporting a vulnerability
Please do not open a public issue for security problems. Use GitHub's private vulnerability reporting on this repository (Security tab, "Report a vulnerability") or contact the repository owner directly. Include steps to reproduce and the affected endpoint or file.

This is a capstone project and is not deployed to production. Reports are handled on a best-effort basis.

## What is implemented
| Area | Control |
|------|---------|
| Passwords | Hashed with BCrypt; never logged |
| Authentication | Stateless JWT bearer tokens, 60-minute expiry, signed with `JWT_SECRET` |
| Authorisation | Public: register, login, `GET /books/**` (except `/books/recommended`), `/categories`, `/authors/**`. Everything else requires a valid token; users only reach their own cart, addresses, orders and wishlist |
| Input | Jakarta Validation on request DTOs; JPA parameter binding (no string-built SQL) |
| Errors | Uniform `application/problem+json`; no stack traces in responses |
| Payments | Simulated. Only the last 4 card digits are stored; the card number, expiry and CVV are accepted only on `POST /payments`, are never persisted or logged, and are never returned |
| Logging | SLF4J; no passwords, tokens or card data |
| Database | Schema managed by Flyway; Hibernate `ddl-auto=validate` |

## Configuration and secrets
- Database settings and the JWT secret come from environment variables: `DB_URL`, `DB_USER`, `DB_PASSWORD`, `JWT_SECRET`.
- The defaults in `backend/src/main/resources/application.properties`, `scripts/setup-db.ps1` and `.bob/mcp.json` (`bookworm` / `bookworm`, a placeholder JWT secret) are **local development values only**. They protect nothing and must be replaced in any shared or real environment: set a long random `JWT_SECRET` and a strong database password.
- Never commit `.env` files, real credentials, tokens or real card data. `.gitignore` excludes `.env`, `*.env`, logs and `backend/target/`.

## Known limitations
- No CORS configuration; the frontend relies on the Vite proxy or the same origin.
- The JWT is stored in browser `localStorage`, so an XSS flaw would expose it. No XSS sinks were found in review, and React escapes output by default.
- CSRF protection is disabled, which is acceptable for a stateless bearer-token API but means cookies must not be introduced without revisiting this.
- No rate limiting or account lockout on login.
- Swagger UI and `/v3/api-docs` are public; disable them in production.
- Tokens cannot be revoked before they expire.

## Recommendations before any real deployment
1. Provide `JWT_SECRET` and database credentials from a secret store; rotate the dev defaults.
2. Serve over HTTPS only and add security headers.
3. Add login rate limiting and configure CORS for known origins.
4. Replace the simulated gateway with a PCI-compliant provider; never handle raw card data.
5. Enable GitHub secret scanning, push protection and Dependabot alerts on the repository.
