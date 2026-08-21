# ADR 0001: Behaviour attaches to vanilla doors through a position-keyed store

- **Status:** Accepted
- **Date:** 2026-08-22

## Context

Locks, knocking, and doorbells are meant to work on **every door in the game**, including the plain oak door a player placed long before installing this mod. That is most of the mod's value: a feature that only works on the mod's own doors is worth far less than one that works on the doors players already have.

Attaching per-door state normally means a block entity, and a vanilla door has none. Adding one means replacing the block with a mod block, which loses the door's vanilla identity, breaks other mods that recognise vanilla doors, and turns installing the mod into a world migration.

## Decision

Per-door state lives in persistent world-saved data keyed by block position, beside the world rather than inside the block. The store is generic over attachment type rather than specific to locks.

A locked oak door remains a completely vanilla oak door. The lock is a record pointing at its position.

## Consequences

Every door in the game gains the mod's behaviour without a single vanilla block being replaced. Uninstalling the mod leaves an ordinary world full of ordinary doors, and other mods that inspect vanilla doors continue to work.

The store being generic means sliding state and future features reuse it instead of each inventing its own persistence.

Position keys mean the store must react to the world changing underneath it. A door that is broken, replaced, or moved by a piston leaves an attachment pointing at a position that no longer holds the door it described. Cleanup is therefore a first-class concern rather than an afterthought, and stale attachments must never silently apply to a different block later placed at the same position.

Lookup happens on every door interaction, so it must not scan. Cost must be independent of how many attachments the world holds, which rules out the obvious list-and-filter implementation.

Accepted drawback: state living beside the world rather than in the block is less discoverable for anyone debugging, and cannot be inspected with the usual block entity tooling.
