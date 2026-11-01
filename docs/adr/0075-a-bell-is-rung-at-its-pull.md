# ADR 0075: A bell is rung at its pull

- **Status:** Accepted
- **Date:** 2026-11-01

## Context

Bells hang high, where they look and sound right, so a mob on the floor could not reach most of them, and neither could a player with rope cutters. Tests passed because their rigs put a bell at reach.

## Decision

**Every bell has a pull at chest height, and the pull is where a bell is rung or cut.**

A pull is a fixture of its own. It is linked to the nearest bell in its site, so a template links them by placing them, with no data to keep in step. Whether a pull is cut lives in the run, as it did for bells. The pull's look follows the run, and is matched again on re-arm and when a player enters, because a re-arm can happen while its chunks are unloaded.

Pulls cannot be broken in survival, or breaking one would be a free way to cut a bell.

A Bailiff is posted with the rest of the garrison and walks after a player, instead of appearing at alarm and holding his post. His collision box is under two blocks high so every doorway fits him.

## Consequences

- A bell with no pull cannot be rung by a Bellringer, so every template must place one. The structure audit checks that.
- The rope above a pull is a separate block placed by the template, so it needs a wall to run up.
