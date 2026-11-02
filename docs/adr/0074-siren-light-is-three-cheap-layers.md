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

- No vanilla sound reads as a klaxon, so the mod ships its own, and it is mono so it has direction.
- Shaders may treat the additive layer differently, and the look needs checking with Sodium and Iris.
- Real moving shadows are out of reach, and the PRD defers them.

## Update: the tint stays on the world

The hand and every GUI item draw from the same lightmap as the world, and GUI items use full block light. So the pulse turned the hotbar, text and held items red. After `WorldRenderEvents.END` the lightmap is now redrawn without the tint, and the next frame draws it tinted again. Vanilla redraws the lightmap once per game tick. This redraws it twice a frame, only while a siren is running, and each redraw is one 16 by 16 upload.

We looked at the cast light pass in Hardwired (its ADR 0004). It would keep colour off the hand and interface too, and its light would come from the lamps and not from any block light. It costs about 680 lines plus tests copied between mods, a worker thread mesh, and a known fault with shader packs. It would replace about 60 lines here.

A stop for a travel sound goes out by sound id, so it also cuts the same sound from another vault door in earshot. A door broken mid-swing sends no stop, so its sound plays out. It would improve the look but not simplify the code, so we did not use it.

The klaxon is now a public domain recording of a WWII US Navy submarine dive alarm, from [Wikimedia Commons](https://commons.wikimedia.org/wiki/File:WWII_submarine_dive_klaxon.ogg). It is cut to two blasts of 1.82 seconds to fit the two second pulse, so `tools/sounds/klaxon.py` is gone.
