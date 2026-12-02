# ADR 0061: A camouflage door is an opaque block that draws another block's model

- **Status:** Accepted
- **Date:** 2026-10-31

## Context

[Issue #167](https://github.com/grabartley/minecraft-heistcraft/issues/167) adds a door that disappears into its wall. A head-on view of a shut door in a plain wall must show nothing. Drawing the right texture is not enough. Neighbours have to shade against it as they shade against a wall, hidden faces have to be culled, light has to stop, stone's random texture rotation has to match, and at a distance it has to mipmap like solid blocks do.

[ADR 0037](0037-a-dyed-door-keeps-its-colour-in-a-block-entity.md) keeps a dye in a block entity on every cell and hands it to the model as render data. That does not suit this door. Cells that swing are removed and placed again, so a block entity at an open position only learns its look from a packet that arrives after the block does, and each swing would flash plain stone. Each cell here has its own look, so the look would also have to be carried across the swing.

## Decision

**The look lives in one attachment on the door's controller.** It is a grid of block states by column and row, kept in the store from [ADR 0001](0001-position-keyed-attachment-store.md) at the origin cell, which never moves. It leaves with the door by [ADR 0009](0009-attachments-leave-with-their-door.md).

**Clients are told each cell's look at both of its positions.** A sync entry lists each cell's shut position, open position, and look, so a client already knows what a leaf looks like before it swings. It follows the lock sync: a delta to the world's players on any change, and a snapshot on joining and on changing world. It also sends a snapshot on respawn, since a respawn in another world fires no world change event. A big snapshot goes in several packets, and only the first one replaces what the client knew. Receiving a change rebuilds the chunk sections of every cell it names. Chunk builder threads read an immutable map, the way `ClientDoorLocks` works.

**The block is opaque, and its shape does the rest.** It is the one door without `nonOpaque`, like a slab or stairs. Shut, its shape is a full cube, so vanilla's own rules make it stop light, take part in ambient occlusion as a solid block, and cull faces both ways. Open, its shape is a leaf four pixels thick, so the same rules let light through and draw the wall again. No lighting or culling code was written for it, and a gametest asks vanilla's `Block.shouldDrawSide` directly.

**The model draws the copied block's model, through the Fabric renderer API only.** It calls that model's `emitBlockQuads` with the copied state, under a quad transform:

- Each quad takes the blend mode of the copied block's render layer. Doors are in the cutout layer, which has no mipmaps, so stone would otherwise shimmer against the stone beside it.
- The random supplier is seeded from the copied block's `getRenderingSeed` at the shut position. A door's own seed ignores its height, so using it would turn stone's texture a different way from the same block at that position.
- A copied block's model offset is applied while shut.
- Open, each quad is turned a quarter turn with the leaf. Quads facing across the leaf are moved to its faces. Other quads are clipped to the leaf, with their texture cut in step, so edges are strips of the block. A face moved in from the cell edge loses its cull face.

**Tints go through a block colour provider** that asks vanilla's `BlockColors` about the copied state at the door's position, so grass follows the biome.

**Only full, solid, opaque, unlit blocks copy.** That rule is checked on the server on placement and on both sides for a look chosen by hand. Fabric's `getAppearance` reports the look, so a connected texture mod joins its neighbours to the door.

**Choosing a look is a use callback ahead of the lock's**, on both sides. Vanilla skips `onUse` for a sneaking player holding an item, and would place the block. A non-cube item falls through to the lock.

**A knock uses the copied block's hit sound** at four fifths of its pitch, rather than one of the six knock recordings, which would make a dirt wall knock like wood.

**Breaking sends the copied block in the break event**, so particles and the break sound match the look.

## Consequences

A camouflage door has no block entities and costs what the blocks it copies cost to draw.

The drawbacks accepted:

- **The whole world's looks are sent on join.** This is the same trade as locks.
- **Leaves do not copy.** They are not opaque, and the door has to be, or walls would cull the faces behind it and leave a hole. So a grass block is the only tinted vanilla block that copies.
- **Some tells remain.** Mining particles, walking sounds and hit sounds come from the door's own stone, because a baked model's particle sprite and a block's sound group take no position. A map shows it as stone. Pick block gives a door. A block outline looks the same as a wall's.
- **A renderer without the Fabric renderer API draws a plain stone door.** Sodium and Indigo implement it.
- **Two doors that swing into the same space** share those positions on the client, and the last synced look wins for that position. Only one can stand there at a time, and this needs two different looks facing each other.
- **The top row takes the lintel even in a wall whose beam differs from the course beside it.** That is the stated rule. A player fixes it by hand.
