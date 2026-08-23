# ADR 0009: An attachment leaves when its door leaves

- **Status:** Accepted
- **Date:** 2026-08-23

## Context

[ADR 0001](0001-position-keyed-attachment-store.md) put per-door state in world-saved data keyed by block position, which buys vanilla-door support at the cost of a store that has no idea the world moved underneath it. A door that is broken, replaced, or pushed by a piston leaves an attachment describing something that is no longer there.

That is worse than untidy. A stale lock entry is invisible until somebody places a new door in the same hole, at which point it silently locks a door nobody locked, with a key nobody was given.

The paths a door can leave a position by are not a short list: a player breaking it, an explosion, a command, another block replacing it, a piston, or another mod calling `setBlockState` directly. Hooking each of them separately guarantees the one nobody thought of is the one that ships.

## Decision

There is one rule: **an attachment belongs to the door standing at its position, and when that door leaves, the attachment leaves with it.** A mover that wants an attachment to travel relocates it first, and anything left behind is removed rather than left pointing at empty air.

Cleanup hangs off `AbstractBlock#onStateReplaced`, which every one of those paths funnels through, rather than off any of them individually. It fires only when the block at the position actually changes, so a door swinging open, which is a state change on the same block, keeps everything attached to it.

Pistons are the only mover in vanilla that relocates rather than destroys, so they claim their attachments explicitly: the piston's own push calculation is read, and every attachment on a moved position is lifted and put back down one block along before the piston touches a single block. Attachments are all lifted before any is replaced, so a column of blocks moving into each other's positions cannot overwrite one that has not moved yet.

Removal reports why it happened, so a future attachment type can drop a lock item where a break should return it and discard it where it should not. That policy belongs to the attachment type, not to this mechanism.

## Consequences

Every removal path is covered by construction rather than by enumeration, including the ones this mod will never call itself. A door destroyed by a piston, a `/setblock` over the top of one, and an explosion all land on the same code.

Vanilla doors are destroyed by pistons rather than pushed, so the relocation path carries no vanilla door today. It exists because sliding and multi-block doors will set their own piston behaviour, and finding out then that attachments do not travel is a worse time to find out.

Accepted drawback: a mod that moves a door by its own means, without going through the piston, is not relocating the attachment, so the attachment is dropped at the old position instead of following. That is the safe failure. It loses a lock rather than teleporting one onto a door somewhere else, and the alternative, guessing where a door went, is how attachments end up on the wrong block.

Accepted drawback: cleanup runs on a hook shared by every block change on the server. It costs an `instanceof` and a same-block comparison per change, and does nothing at all until an attachment type is registered.
