# ADR 0111: Skills are paid by the run

- **Status:** Accepted
- **Date:** 2026-12-24

## Context

[Issue #435](https://github.com/grabartley/minecraft-heistcraft/issues/435) adds the three skill trees from the PRD. The shared `skills` module already holds points, ranks, saving, the skill screen and the power bar. This mod had to decide what pays experience, how a part payment is remembered, and what a power does before its own effect is built.

## Decision

**The run remembers what it has paid.** `HeistDeeds` holds the skill experience a player has had from the run, beside their boxes and deaths. A death pays a quarter, and a later success in the same run pays the full amount less what is there. A re-armed structure starts a new run, so it pays in full again with no extra work.

**Opening a deposit box is what counts.** The run also remembers who has opened a deposit box, because a quarter is owed for opening one even if nothing was taken. The count of boxes looted could not be used: it includes footlockers and crew boxes, and it misses a player who only looked.

**The record is kept before `skillXpScale`.** It counts toward the vault's own amount, and the scale is applied as each payment is made. Changing the setting in the middle of a run changes only what is still to be paid.

**Nothing is recorded when nothing was paid.** With skills off, or for a player who already has points for every skill, the run is left as it was. If skills are turned on again before the player gets away, they are paid as normal.

**Each vault's amount is data.** It sits in the vault type, so a data pack that adds a vault also sets what it teaches.

**Messages wait their turn.** Experience paid on death shows after the respawn, and a new point shows after that. After a getaway the point waits for the getaway message to be read. What is waiting is saved with the player, so leaving the game does not lose it.

**Powers refuse until they are built.** Every power is in the tree and can be learned, but using one says it is not ready and starts no cooldown. The trees are complete and tested now, and each effect replaces the refusal in its own change.

## Consequences

- Points can be spent on skills whose effects are not built yet. `/heistcraft skills reset` gives them back.
- Logging out inside a vault is not leaving it, so it pays nothing until the player comes back and leaves or dies.
- A new vault type that sets no amount pays 200, the same as a Waystation.
- The key named in the message is the shared module's key, held here as text because the server has no key bindings. A test fails if the shared module no longer has a key by that name.
