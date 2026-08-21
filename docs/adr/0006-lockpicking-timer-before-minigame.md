# ADR 0006: Lockpicking ships as a timer before the minigame

- **Status:** Accepted
- **Date:** 2026-08-22

## Context

The intended lockpicking experience is an interactive pick-and-tension minigame in the style of Skyrim: rotate a pick, feel for the sweet spot, apply tension, break picks when wrong.

That is a substantial piece of work. It needs a custom screen, continuous input handling, per-tier difficulty tuning, and server validation that cannot be bypassed by a modified client sending a success it did not earn. It is also the kind of feature that is easy to start and hard to finish well.

Meanwhile lockpicking is a dependency of the whole locks feature, since it is the escape hatch for a lost key and the counterplay to a locked base.

## Decision

Lockpicking ships in two stages against the same server-side validation:

1. **A timed attempt**, held for a duration scaling by the lock's metal tier, with failures consuming or breaking picks. Fully functional on its own.
2. **The interactive minigame**, replacing the timer with the pick-and-tension interaction, using the same validation underneath.

## Consequences

The locks feature is never blocked on the minigame. Stage one delivers everything locks depend on: a way through without a key, a real cost, and difficulty that scales by tier.

Designing the server validation first, against the simpler client, means the security model is settled before the complicated interface is built on top of it. Building the minigame first would risk a validation model shaped around whatever the minigame happened to send.

The metal tier progression, from gold through copper, iron, and diamond to netherite, is a difficulty axis both stages share. Netherite being unpickable at any stage means there is always one tier of guaranteed security, so a player who wants a truly secure door has one, and losing that key is a deliberate consequence rather than an oversight.

Accepted drawback: players meet the less interesting version first, and the timer must still feel acceptable rather than obviously temporary, since "we will replace this later" is not a defence for shipping something unpleasant. If the minigame is never built, stage one has to stand on its own.
