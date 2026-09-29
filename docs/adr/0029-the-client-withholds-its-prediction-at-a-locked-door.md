# ADR 0029: The client withholds its prediction at a locked door

- **Status:** Accepted
- **Date:** 2026-09-29
- **Refines:** [ADR 0026](0026-the-server-decides-picking-and-the-client-only-draws-it.md), which keeps every lock decision on the server

## Context

Using a locked door showed it swinging open for a frame before it snapped shut ([#103](https://github.com/grabartley/minecraft-more-doors/issues/103)). The lock worked, since the server never opened the door. The flicker came from vanilla's client prediction: the lock logic only ran on the server, so on the client the use passed straight through to `DoorBlock.onUse`, which flipped `OPEN` locally and played the open sound until the server's correction arrived.

The client already mirrors every lock for drawing. What it could not do was find the lock for the cell that was clicked: a lock sits at one anchor, and for a multi-block door the anchor comes from structure data that only the server has.

## Decision

**The client makes the same decision the server makes, and uses it only to decide whether to predict.**

- `LockUseDecision` is one pure function from the held item, the fitted lock, whether the door is lockable, sneaking, key access, and the lock config to a `LockOutcome`. The server's `LockUse` acts on its answer. A client use callback asks it the same question.
- When the answer is anything but `PASS`, the client callback returns `SUCCESS`. Fabric then sends the interaction to the server and skips vanilla's client `onUse`, so there is no local open and no open sound. When the answer is `PASS`, vanilla predicts exactly as it always has, so an unlocked door opens with no added delay.
- The lock sync carries the cells each lock guards, worked out on the server by `LockAnchor.cellsOf`: both halves of a plain door, and every cell a multi-block door occupies shut or swung open. The client resolves a click through that index, so no anchor geometry is repeated client side.

The client never locks, unlocks, opens, or picks anything. Its answer only withholds a guess.

## Consequences

A locked door no longer shows itself opening, and the fitting, key, and picking interactions stop predicting a door swing they were never going to cause.

The drawbacks accepted:

- **A stale mirror withholds or allows one guess wrongly.** If a lock changes between the server sending it and the click, the client may skip prediction on a door that now opens, which costs one round trip of delay, or predict on one that is now locked, which is the old flicker once. The server still decides.
- **The sync is larger.** Every entry carries its guarded cells. A plain door adds two positions and the widest multi-block door a few dozen, well under the entry cap.
- **The client reads the mirrored config.** A server that switches locks off stops the client withholding as soon as the config sync lands, and not before.
