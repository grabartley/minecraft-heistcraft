---
name: prd-gap-audit
description: Find what docs/prd.md asks for that the code does not do. Use before a release, before calling a feature done, or when the board is empty but the product might not be finished.
---

# PRD Gap Audit

Closed issues do not prove a feature works. This checks the code itself.

Run it in one read-only agent, so the reading stays out of the main session. Brief it to:

- Read `docs/prd.md`, and check each requirement against the code. Do not trust issue state.
- Follow real call paths. A vanilla path into a door, such as `OpenDoorsTask` or an explosion, skips the mod's own handlers, and that is where gaps hide.
- Report at most 40 lines: gaps ordered by player impact, each with `file:line` and a PRD id, plus one line for each area that is fine.
- Only call something missing after reading the code that would do it, and say what was run. Reading is not running.

For each gap, decide which side is wrong before fixing. Where the code is deliberate and an issue or ADR says why, fix the PRD. Otherwise fix the code and add a test that fails without the fix. Behaviour that exists only in a running world gets a gametest.
