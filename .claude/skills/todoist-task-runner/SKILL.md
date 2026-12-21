---
name: todoist-task-runner
description: >-
  Run ready Todoist tasks for this project: read config/todoist.yaml to locate the
  project/section, pick ready-to-do tasks, implement them, verify the result, then mark
  them as ready for review (do sprawdzenia). Use when the user asks to take a task from
  Todoist, execute the next Todoist task, or work from the configured Todoist backlog.
---

# Todoist Task Runner

Use this skill when work should be pulled from Todoist for this repository.

## Config

- Source of truth: `config/todoist.yaml`.
- Expected shape:
  ```yaml
  todoist:
    project: Programowanko
    section: Aplikacja beauty saloon
  ```
- `project` and `section` select the Todoist scope. If the config changes, follow it.

## Workflow

1. **Read config**: load `config/todoist.yaml` and resolve `project` + `section`.
2. **Resolve scope in Todoist**:
   - Find the project by name (`find-projects` / `get-overview`).
   - Confirm the section exists in that project.
   - List active tasks in that project+section (`find-tasks` with `projectId` and `sectionId`, `responsibleUserFiltering="all"`).
3. **Pick ready tasks** ("gotowe zadanka do robienia"):
   - Pick open (not completed/deleted) tasks from the configured section.
   - Skip tasks that are clearly blocked (e.g. label `czeka` / "waiting") or explicitly marked as not ready in content.
   - If the user named a specific task, do that one.
   - If multiple are ready, pick the smallest/oldest clear one first unless user says otherwise.
4. **Understand before changing**:
   - Read the full task (`fetch-object`, `includeChildren: true`) and comments.
   - Inspect the repo and existing docs; follow repo conventions.
5. **Implement**:
   - Make the smallest complete change that satisfies the task.
   - Add/update docs for anything a next developer/agent needs (setup, run, verification, decisions).
6. **Verify**:
   - Run the relevant check (tests/build/smoke test). Do not claim done without verification.
   - For this repo, the canonical checks are:
     - `make check` — Gradle tests (local Java+Gradle or Docker fallback).
     - `make up` — dev stack (app + PostgreSQL), then confirm `GET http://localhost:8080/health` returns `{"status":"ok","database":"up"}` (the endpoint runs `SELECT 1` through the health query/repository).
     - `make down` — stop the stack afterwards unless the user wants it running.
7. **Mark as ready for review ("do sprawdzenia")**:
   - Do **not** complete/close the task.
   - Add a Todoist comment summarizing what was done, how it was verified, and any follow-up.
   - When review tags/sections are prepared (tags are not prepared yet), also apply the agreed label/section for review. Until then, the review comment is the marker.
   - If the user asks to complete it, only then use `complete-tasks`.

## Comment template

Use a short, factual comment:

```
Gotowe do sprawdzenia.

Co zrobiono:
- ...

Jak sprawdzono:
- ...

Uwagi / next:
- ...
```

## Safety / hygiene

- Never delete or overwrite unrelated user work.
- Do not guess Todoist IDs/names; resolve from config + API.
- Respect Todoist tool rules: use `reschedule-tasks` for date moves, don't re-send projectId/sectionId to `update-tasks`, etc.
- Keep changes scoped to the task; note follow-ups instead of silently expanding scope.
