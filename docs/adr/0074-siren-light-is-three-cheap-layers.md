# ADR 0074: Siren light is three cheap layers

- **Status:** Accepted
- **Date:** 2026-11-01

## Context

A vault lamp at alarm has to read as a rotating red emergency light. Vanilla block light is white, stored per block, and slow to change, so moving it each tick would be a lighting storm.

## Decision

**Three layers, each cheap, with no moving block light.**

- A block entity renderer on the lamp draws additive beams, raycast so they stop at walls. It returns at once unless the lamp's own state is at alarm or above.
- A mixin wraps the lightmap's pixel write and tints block light red on a pulse. Sky light is left alone, so only lit rooms react.
- The server changes the lamp's light level on its two second beat, and only then.

The server sends one payload with the band on entry, exit, and change. Everything else on the client reads world time, so two clients match with no further traffic.

Lamps gain a block entity with no saved data. A lamp from an older world gets one the first time its band changes, because `setBlockState` creates it.

## Consequences

- The klaxon is synthesised by `tools/sounds/klaxon.py`, because no vanilla sound reads as a klaxon, and is mono so it has direction.
- Shaders may treat the additive layer differently, and the look needs checking with Sodium and Iris.
- Real moving shadows are out of reach, and the PRD defers them.
