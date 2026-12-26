---
name: pr-review
description: Reviews Learning Tracker changes using the app study loop, file map, and scoped checklist. Use when reviewing a PR, branch, or local diff, or when the user asks for a code review. Does not require tests or coverage.
---

# Learning Tracker PR review

Review only the surfaces the diff touches. Do not require automated tests or coverage.

Read these files as needed:

- [file-map.md](file-map.md) — which files own which behavior
- [study-loop.md](study-loop.md) — routes, APIs, session states, known traps
- [checklist.md](checklist.md) — pass/fail items

## Steps

1. Resolve the diff. For a PR, use `gh pr view` and `gh pr diff` when `gh` is available.
2. Open [file-map.md](file-map.md) and mark the changed surfaces.
3. Read the changed files. Prefer code over comments or docs.
4. Apply [checklist.md](checklist.md). Run **A. Always** plus only the matching scoped sections.
5. If study, quiz, notes, plan, archive, or AI code changed, read [study-loop.md](study-loop.md) and check the known traps.
6. Walk only the changed screens. Use `http://localhost:5173` and `http://localhost:8081` when they are already running.
7. Return findings. Do not post GitHub comments unless the user asks.

## Scope map

| Diff touches | Review |
|---|---|
| Auth, JWT, login, signup | Auth screens and token use |
| Aims, plan, remaining topics | Create, plan, reorder, confirm |
| Session, quiz, notes, `StudyService` | Today → quiz → notes |
| Dashboard, calendar, archive, share | History and past-goal read-only |
| `ai/*`, `IAIService`, `python-ai` | Generation only. Scoring stays in Spring Boot |
| Docs only | Docs match the app. Skip the live loop |

## Hard rules

- No invented findings.
- No test or coverage gate.
- Manual walkthrough of the changed screens is the verification bar.
- Documented AI fallback to the local adapter is allowed.
- React must not score the quiz or hold the AI key.
- Secrets and `application-local.properties` must not be committed.

## Output

```markdown
## Review — Learning Tracker [<PR or local>]
**Surfaces:** <auth | plan | study | history | ai | docs>
**Verdict:** Ready | Needs changes

### Findings
| Severity | Location | Title |

### Checklist
Pass / Fail / N/A for Always plus the scoped sections.

### Manual check
Changed screens only.
```

Severities: `Critical` | `Must-fix` | `Should-fix` | `Question` | `Nit`.

`Ready` only if no Critical or Must-fix remains.
