---
name: demo-recording
description: Prepare the demo video script and checklist showing how Bob was used end to end (wireframes, spec, code, DB, tests, PR). Use before recording the submission video.
---

Create `docs/demo-script.md` with timed sections (target 8-10 minutes):
1. Intro (30s): goal, stack, Bob setup (AGENTS.md, skills, agents, MCP).
2. Wireframes -> entities and features (1 min), show `docs/wireframe-analysis.md`.
3. Prompt to Bob for OpenAPI spec and the result (1.5 min).
4. Prompt for Spring Boot generation, project structure review (2 min).
5. PostgreSQL + Flyway, query tables via MCP (1 min).
6. Run app, call APIs in Insomnia: login, browse, cart, checkout, pay, cancel (2.5 min).
7. Tests and ICA/Bob test generation results (1 min).
8. GitHub PR walkthrough, lessons on working with AI (30s).
Pre-flight checklist: DB running, app starts clean, seed data present, Insomnia collection imported, PR open, terminal font large, no secrets visible.
Record the exact prompts used so the video can show how AI was leveraged, not only the outcome.
