---
name: git-pr-workflow
description: Initialize git, create the feature branch, commit in logical steps, push to the personal GitHub repo and open a pull request with API documentation. Use when checking in work.
---

1. `git init` if needed; confirm `.gitignore` excludes `target/`, `.env`, logs.
2. `git checkout -b feature/api-implementation`.
3. Commit in logical steps (docs -> spec -> schema -> code -> tests) with imperative messages.
4. Authenticate once: `gh auth login`. Create repo: `gh repo create <name> --private --source . --remote origin` (or add an existing remote).
5. Push: `git push -u origin feature/api-implementation`.
6. Open PR: `gh pr create --base main --title "Implement Spring Boot API for e-commerce" --body-file docs/pr-description.md`.
7. Give the manager access: `gh api -X PUT repos/<owner>/<repo>/collaborators/<manager-username>`.
8. PR body must contain: summary, how Bob was used, run instructions, endpoint list, test results, link to `docs/openapi.yaml`.
Use `scripts/git-checkin.ps1` for the mechanical steps. Never force-push.
