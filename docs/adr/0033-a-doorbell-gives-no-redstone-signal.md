# ADR 0033: A doorbell gives no redstone signal

- **Status:** Accepted
- **Date:** 2026-09-30

## Context

The doorbell is built on vanilla's button, so it places on any wall, floor or ceiling and stays pressed for a while. [Issue #39](https://github.com/grabartley/minecraft-heistcraft/issues/39) left open whether it should also give a redstone pulse, like the button it is built on.

A doorbell belongs beside a door, and that is where a pulse does harm. A button strongly powers the block it hangs on, so a doorbell on the wall beside a door opened that door the first time it was pressed. Scripted QA caught it. Blocking power into the wall was not enough: weak power still opened a door that touched the bell's own cell, and blocking power into door cells was not enough either, because a wide door also checks the empty cells it swings into. Each fix was a new exception, and a door from another mod could need yet another one.

## Decision

**A doorbell gives no redstone signal at all.** It emits no power, weak or strong, in any direction, and redstone does not connect to it. Pressing it chimes and visibly pushes the button in, and it stays in until it can chime again.

## Consequences

A doorbell can never open a door: not a vanilla door, not one of this mod's wide or saloon doors, and not a door from another mod. That holds by construction, not because every kind of door is on a list.

The drawback accepted: a doorbell cannot drive a contraption. A player who wants a pressed bell to also light a lamp or ring a note block places an ordinary button next to it.
