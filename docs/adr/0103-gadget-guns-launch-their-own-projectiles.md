# ADR 0103: Gadget guns launch their own projectiles

- **Status:** Accepted
- **Date:** 2026-12-23

## Context

[Issue #295](https://github.com/grabartley/minecraft-heistcraft/issues/295) asks for seven guns that do something other than hurt: cut redstone, pin a target, pull it in, string a zipline, mark it, light a room or throw gas. A bullet of the shared guns module lives for a moment and is gone. Most of these need something that stays in the world.

Redstone has no off switch in vanilla. Power is worked out block by block, on demand, from the neighbours.

## Decision

**The gun stays a shared gun, and only what leaves the barrel changes.** The guns module gained a launch event for this. A gadget gun is an ordinary data file, so aiming, spread, recoil, reloading, wear and jams are the same as for any other gun. Paint pellets do not need to stay in the world, so they are plain bullets with an effect.

**A jam is a field that every power reading asks about.** `RedstoneJams` keeps the active fields for each world. Small mixins make power read as zero inside one, whichever mod the power comes from, and the blocks in and around it are told to look again when a field starts and ends. Nothing is broken or replaced, so a circuit comes back as it was. Fields are saved with the world.

**Our own fixtures ask the field themselves.** Vault lamps, shutters and tripwires do not run on redstone. They check for a jam where they already work out their state.

**A net uses the same hold as a sleeping mob.** `Pins` keeps a clock on the entity, as `Stuns` does. Bosses are slowed by halving the distance they move, because most of them ignore Slowness.

**The flare places a vanilla light block.** It needs no dynamic lighting mod and looks the same for everyone. The flare removes the block when it burns out and remembers it through a restart.

**The rider of a zipline sits on an entity that the server moves.** The client already knows how to follow a vehicle, so the ride is smooth and the server stays in charge of where the player ends up.

## Consequences

- Every power reading now checks for a jam. With none active this is one lookup of an empty map.
- A block that works out power without asking the world is not jammed.
- Only the lamps in the `redstone_lamps` block tag raise heat when they go dark, so a furnace that burns out is not mistaken for one. A data pack can add more.
- Between the start of a jam and its end, a repeater or a comparator drops the signal it was holding, so a clock can start from a different point.
- A flare that lands on carpet or in grass puts its light in the nearest free block. One walled in on every side gives Glowing but no light.
- Nets, harpoons and paint ask as a hit would, and act only after every mod that protects an area or a player has had its say.
- A zipline drops its rider if a block is placed in the way.
