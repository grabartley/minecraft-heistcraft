# ADR 0002: Doors detect their opening instead of shipping an item per size

- **Status:** Accepted
- **Date:** 2026-08-22

## Context

The mod supports doors from 2 to 5 blocks high and 1 to 5 wide. Handled the obvious way, each size is its own block and item.

Four heights times five widths is twenty size combinations. Multiplied across even a handful of door styles that is well over a hundred items, each needing a recipe, an item sprite, a block model, a blockstate file, and a creative tab entry. The registry bloat alone is a burden, and choosing from a menu of a hundred near-identical items is a poor experience for the player doing the choosing.

## Decision

One item per style. On placement the door detects the opening it was placed into and fills it.

Supported range is height 2 to 5 and width 1 to 5, both bounds configurable. Height 2 by width 1 is a vanilla-sized door, so by default the mod never refuses to place into an ordinary doorway. A server owner who raises the minimum can make it refuse one, which [ADR 0012](0012-door-size-bounds-are-always-enforced.md) covers. An opening larger than the maximum yields a maximum-size door centred on the clicked position rather than a refusal.

## Consequences

Item count equals style count. Adding a style adds one item rather than twenty, which is the difference between a maintainable content mod and an unmaintainable one.

The mechanic is better than the one it replaces. The player builds the shape they want and the door conforms to it, instead of measuring an opening and then hunting for the matching item.

Oversized openings yielding a centred maximum-size door rather than an error matters more than it looks. A player clicking into a cathedral archway should get a door, not a rejection, and refusing would make the feature feel broken exactly when someone is being ambitious with it.

Accepted drawbacks: frame detection is genuinely harder than placing a fixed-size block, and it must be predictable, because a player who cannot tell what shape they will get before clicking will not trust it. Detection also has no meaningful equivalent for vanilla doors, so this is one of the few features that does not reach them.
