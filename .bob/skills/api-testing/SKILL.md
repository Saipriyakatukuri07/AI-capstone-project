---
name: api-testing
description: Generate and run tests for the Book Worm backend (unit, MockMvc, integration) and an Insomnia/HTTP collection to verify every endpoint against the OpenAPI spec. Use when writing tests or validating APIs.
---

1. Unit tests (JUnit 5 + Mockito) for service rules: order total (508 + 62 - 100 = 470), coupon validity, gift-point cap, delivery date, cancel at 47h (allowed) vs 49h (409), recommendation fallback.
2. Web layer tests with `@WebMvcTest` / MockMvc for status codes, validation errors (review > 100 chars, rating 6), and 401 on protected routes.
3. Integration tests with `@SpringBootTest` against H2 (PostgreSQL mode) or Testcontainers: register -> login -> browse -> add to cart -> checkout -> pay -> cancel.
4. Create `docs/api-tests/bookworm.http` (VS Code REST Client / Insomnia importable) covering every endpoint with the flow above, plus `docs/api-tests/README.md` with run instructions.
5. Verify responses match `docs/openapi.yaml`; report any drift as a defect in either the code or the spec.
6. Run `scripts/test-backend.ps1`; report counts of passed/failed/skipped. Optionally use an ICA test agent (API testcase generator) on `docs/openapi.yaml` and store its output in `docs/api-tests/ica/`.
