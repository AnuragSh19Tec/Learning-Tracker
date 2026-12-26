---
name: unslop-audit
description: Runs a read-only Unslop craft audit of the Learning Tracker UI and writes fix plans. Use when the user says unslop this, asks for an Unslop audit, a pre-ship craft review, or wants generated UI checked before it ships.
---

# Learning Tracker Unslop audit

This skill wraps the installed Unslop plugin for this repo. The audit is read-only. Do not change app source. Write plans under `plans/`.

## Steps

1. Find the installed Unslop audit skill:

```bash
node .cursor/skills/ui-change/scripts/find-unslop.mjs
```

   The detector path ends in `skills/audit/scripts/detect.mjs`. Read the sibling `skills/audit/SKILL.md` and follow that skill.

2. Read `.cursor/skills/ui-change/design-system.md` and `.cursor/skills/pr-review/checklist.md` during recon. Those files are project contracts.

3. Pin the live canon from the `unslop` MCP server:
   - `unslop://canon-index/latest`
   - `unslop://canon-topic/{version}/process`
   - `unslop://canon-topic/{version}/interface`
   - `unslop://canon-topic/{version}/copy`

4. Run the detector on `frontend`. Hex values in `:root` inside `frontend/src/index.css` are the token source, not instance slop.

5. Walk the live screens at `http://localhost:5173` with Playwright or Cursor browser tools when the servers are up.

6. Write one plan per fix or tight cluster to `plans/NNN-slug.md`, plus `plans/README.md`.

7. Stop after the audit summary. Apply a plan only when the user says `unslop execute <plan>` or asks to implement that fix. Then follow `.cursor/skills/ui-change/SKILL.md`.

## If Unslop is missing

If the plugin, detector, or MCP canon is missing, say what is missing. Do not issue a pass. Offer the install or reconnect step and wait for the user.
