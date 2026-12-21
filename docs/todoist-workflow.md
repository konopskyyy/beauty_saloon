# Todoist workflow (agent skill)

This repo includes a small workflow for pulling ready tasks from Todoist and marking them for review.

## Config

Source of truth: `config/todoist.yaml`

```yaml
todoist:
  project: Programowanko
  section: Aplikacja beauty saloon
```

The agent reads this file to know which Todoist project/section to work from.

## Skills

One shared skill file serves both harnesses:

- Single source of truth: `.claude/skills/todoist-task-runner/SKILL.md`

Claude Code loads it natively from `.claude/skills/`. OpenCode discovers the same directory as a project compatibility source, so there is no duplicate under `.opencode/skills/` to keep in sync. Edit only this file.

Skill name: `todoist-task-runner`.

## What the skill does

1. Reads `config/todoist.yaml`.
2. Finds the configured project/section in Todoist and lists active tasks.
3. Picks a ready-to-do task (or the one the user specified).
4. Implements it in the repo and updates docs as needed.
5. Verifies the result (runs tests/build/smoke check).
   - For this repo: `make check` (tests) and `make up` + `curl http://localhost:8080/health` (stack smoke; expect `{"status":"ok","database":"up"}`). Use `make down` to clean up.
6. Marks the task as **ready for review** ("do sprawdzenia") by adding a factual Todoist comment with what was done and how it was verified.
   - It does **not** complete the task.
   - Review labels/section tags are not prepared yet; once agreed, the skill should also apply the review tag/section.

## Current convention (until tags exist)

- "Gotowe do zrobienia" = open task in the configured section, not blocked.
- "Do sprawdzenia" = task left open + comment starting with `Gotowe do sprawdzenia.` describing implementation and verification.

## Safety notes

- Never guess Todoist IDs; resolve via API.
- Use `reschedule-tasks` for date moves (not `update-tasks`).
- Do not re-send existing `projectId`/`sectionId`/`parentId` to `update-tasks`.
