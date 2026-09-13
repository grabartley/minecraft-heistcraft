# ADR 0003: Wide doors split into double doors by default

- **Status:** Accepted
- **Date:** 2026-08-22
- **Superseded in part by [ADR 0018](0018-a-leaf-is-one-door-and-it-swings-by-moving.md):** the split table below is no longer what ships. An odd width now places a single leaf rather than an uneven pair.

## Context

Once a door can be up to five blocks wide, how it opens becomes a physical question. A door swings about its hinge, sweeping an arc equal to its width perpendicular to the wall.

At one or two blocks that is fine. At four or five it is absurd: the leaf sweeps a five-block arc into whatever is in front of it, clipping through furniture, walls, and terrain, and requiring an implausible amount of clear floor.

## Decision

Doors two blocks wide and over split into double doors by default, rather than splitting being an option a player opts into.

| Opening width | Default result |
|---|---|
| 1 | Single leaf, matching vanilla |
| 2, 4 | Double door, split evenly |
| 3, 5 | Double door, uneven split, extra column on the hinge side |

Sneak-placing forces a single leaf at any width, reusing the vanilla convention that sneaking modifies placement.

## Consequences

The default produces a door that works in the space players actually have. Making splitting opt-in would mean the common case is the broken one, and most players would meet the clipping problem before discovering the setting.

Each leaf sweeps half the width, so a four-wide double door needs two blocks of clearance rather than four.

Sneak-to-modify costs no discovery burden, since players already expect sneaking to change placement behaviour.

Accepted drawback: the uneven split on odd widths is the weak point. A three or five wide opening cannot divide evenly, so one leaf is wider than the other, which is visible and slightly unsatisfying on a grand entrance. A central mullion post is the alternative and looks better at five wide, at the cost of consuming a block of the opening. This remains open and is flagged on the implementing issue rather than settled here.
