---
name: commit-style
description: >-
  Write git commit messages in this repository's style. Use when creating a commit,
  amending a commit message, or when the user asks for a commit in the project's format.
---

# Commit Style

Use this skill when making git commits in this repository.

## Observed style

Match the existing history (`git log --oneline -n 10`):

- Subject: `type: short imperative summary`
  - Types seen: `feat`, `chore` (use `fix`, `refactor`, `docs`, `test` when appropriate).
  - Lowercase after the colon; no trailing period.
  - Keep it specific and short.
- Body (optional but preferred for non-trivial commits):
  - One blank line after subject.
  - Bullet list with `- ...` describing concrete changes.
  - Each bullet states what changed; mention verification/behavior impact only when useful.

## Examples from this repo

Simple:

```text
feat: init app
```

With body:

```text
feat: add database health check and modularize packages

- add CQS database health query with repository port and JDBC adapter (SELECT 1)
- return status and database fields from GET /health
- move controllers into auth/ and health/ packages, add common package
- drop legacy Maven target/, duplicate OpenCode skill and redundant application.properties
- update docs and the shared skill for the new health response
```

## Workflow

1. Inspect recent commits before writing the message: `git log --oneline -n 5` (and `git show -s --format="%B" <sha>` if needed).
2. Stage only intended files; check `git status` and `git diff --staged`.
3. Pick the type that matches the change (`feat` for user-visible capability, `chore` for tooling/maintenance, etc.).
4. Write the subject in the same format as existing commits.
5. Add a short bullet body for non-trivial commits; omit body for tiny obvious commits.
6. Do not mention AI/tools in the commit message unless the user asks.

## Safety

- Never rewrite pushed history unless the user explicitly asks.
- If amending, confirm the commit is local and unpushed (`git status`, branch tracking) before `--amend`.
