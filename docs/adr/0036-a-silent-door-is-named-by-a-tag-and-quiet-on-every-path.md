# ADR 0036: A silent door is named by a tag and is quiet on every path

- **Status:** Accepted
- **Date:** 2026-10-01

## Context

[Issue #123](https://github.com/grabartley/minecraft-heistcraft/issues/123) adds the sculk door. STYLE-19 says it opens and closes without a sound and without a vibration, so a sculk sensor, a shrieker, or a warden never reacts. A11Y-5 and STYLE-20 say only opening and closing go quiet: its knock and its lock rattle stay audible.

A door that opens can reach the world by two routes. A door placed by its item belongs to a structure, and every swing of a structure, by hand or by redstone, goes through `DoorStructureToggle.announce`, which plays the open or close sound and emits `BLOCK_OPEN` or `BLOCK_CLOSE`. A door block with no structure, for example one set with `/setblock`, falls back to vanilla's `DoorBlock.setOpen` when used and `neighborUpdate` when powered, which play the block set's sound and emit the same game events themselves.

The open and close sound already has a home: it comes from the door's `BlockSetType`. The vibration has no such home. Vanilla has no notion of a door that opens without one.

## Decision

**A door is silent when its block is in the `heistcraft:silent_doors` block tag. A silent door skips the sound and the game event at both places a door announces itself.**

- `DoorStructureToggle.announce` asks `SilentDoors.isSilent` and returns before playing a sound or emitting an event when the block is in the tag. This covers every structure swing, by hand and by redstone, whatever the door's size.
- `DoorOpeningMixin` wraps the `emitGameEvent` call in vanilla's `setOpen` and `neighborUpdate` and drops it for a block in the tag. This covers a loose door outside any structure, opened by hand or by redstone.
- The sculk door's block set type also names `INTENTIONALLY_EMPTY` as its open and close sound, so vanilla's own path has nothing to play.

The knock is a separate path. It now emits `BLOCK_ACTIVATE` for every door, the way vanilla treats a sound a player makes on a block, so a sensor hears a knock on any door, the sculk door included.

## Consequences

Silence is one tag check in two places, and the tag is the single list of which doors are silent. A gametest pins a sculk sensor next to a sculk door opened by hand and by redstone, both inside a structure and outside one, and pins the same sensor waking for a quartz door, so the silent cases cannot pass because the sensor is deaf.

The drawbacks accepted:

- **A data pack can make any of this mod's doors silent** by adding it to the tag. The PRD says the sculk door is the only silent door. That still holds for what the mod ships, and a server owner who deliberately changes it gets what they asked for.
- **The tag reaches vanilla doors only on the vanilla path.** A vanilla door added to the tag stops emitting its vibration but still plays its block set's sound, because that sound belongs to vanilla's block set and this mod does not replace it.
- **Knocking on any door now wakes sculk sensors.** That is new for every door, not just the sculk door. It matches how vanilla treats a player making a sound on a block, and a knock is meant to be heard.
