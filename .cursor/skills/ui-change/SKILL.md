---
name: ui-change
description: Changes Learning Tracker UI using the existing design system, the live Unslop canon, and Playwright or browser checks. Use when implementing, fixing, polishing, restyling, or reviewing frontend pages, CSS, buttons, layout, drag and drop, or any prompt that changes what the learner sees.
---

# Learning Tracker UI change

Use this skill for any prompt that changes the UI. Do not wait for the user to say Unslop or Playwright.

Read [design-system.md](design-system.md) before editing frontend files.

## Workflow

1. Record the current user request. That request outranks generic style lists.
2. Map the screens and files from [design-system.md](design-system.md). Change only what the request needs.
3. Pin the Unslop canon:
   - Confirm the `unslop` MCP server is connected.
   - Read `unslop://canon-index/latest` and keep that version for the whole change.
   - Read `unslop://canon-topic/{version}/process`, `.../interface`, and `.../copy`.
   - If the canon cannot be read, say so and continue with the project design system. Do not invent a canon pass.
4. Implement with existing tokens, button classes, and layout patterns. Extend `frontend/src/index.css` or `frontend/src/App.css` when the gap is shared. Do not add a new UI library unless the user asks.
5. Run the Unslop detector on `frontend` when the locator finds it:

```bash
node .cursor/skills/ui-change/scripts/find-unslop.mjs
node <detect.mjs path> frontend --json
```

   Hex values in `:root` inside `frontend/src/index.css` are the token source. Do not treat those definitions as instance slop.

6. Verify the changed screens in the browser. Prefer Playwright MCP, then Cursor browser tools.
   - App: `http://localhost:5173`
   - API health: `http://localhost:8081/api/health`
   - Walk the changed flow end to end: click, type, submit, navigate.
   - Check related screens that share the same state.
   - Check empty, error, and narrow-width states when the change can affect them.
   - A screenshot alone is not verification.
7. If a server is down, start it or report what could not be verified.

## Product contracts

- React talks only to Spring Boot through `frontend/src/api.ts`.
- Before confirm, topics can be edited, dragged, or moved with the keyboard.
- After start, only remaining topics can be reordered or split. The unfinished topic stays first.
- Drag is the pointer reorder control on plan and remaining-topic lists.
- Removing Up/Down, or any other keyboard path, needs a remaining keyboard reorder path.

## Do not

- Do not run a full Unslop audit unless the user asked for one. Use `unslop-audit` for that.
- Do not invent findings, tokens, or components.
- Do not require automated tests or coverage.
- Do not commit secrets or `application-local.properties`.
