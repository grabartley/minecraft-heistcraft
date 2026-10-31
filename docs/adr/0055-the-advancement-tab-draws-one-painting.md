# ADR 0055: The advancement tab draws one painting

- **Status:** Accepted
- **Date:** 2026-10-31

## Context

[Issue #160](https://github.com/grabartley/minecraft-more-doors/issues/160) gave the tab a 16 by 16 tile, as PRD ADV-2 first asked. Any 16 pixel tile reads as wallpaper, and every one tried was rejected. The chosen background is one locksmith's blueprint, 512 by 256, that wraps seamlessly on both axes.

Vanilla `AdvancementTab.render` draws the background as 16 by 16 tiles, and tells `DrawContext.drawTexture` that the texture is 16 by 16. Any larger file is squashed into each tile. An advancement's JSON can only name the file.

## Decision

**A client mixin wraps the one `drawTexture` call in `render`.** For the blueprint it draws from the painting's own size, at the column and row that the tile covers. For any other texture it makes the same call vanilla made, so other tabs are untouched.

**The tile loop stays.** The painting's size is a multiple of 16, and vanilla places tiles at a multiple of 16 from the origin. So every tile lands whole on the painting, and none crosses the seam. Each tile needs one draw, and vanilla's loop still covers the tab.

**The tab is named by its texture.** The root's `display.background` is the only data the mixin reads, so there is no list of tabs to keep.

**The wrap arithmetic is `PaintingScroll`.** It is pure and unit tested. A tile's column is its distance from the origin, wrapped to the painting, so the painting pans with the advancements.

## Consequences

A client without the mixin is not a case, because the mod is required on the client.

A resource pack that replaces the file must keep it 512 by 256. A different size stretches, because the size is a constant and not read from the file.

Accepted drawback: a mixin on a vanilla draw call has to be rechecked on every Minecraft update. The injection is required, so a moved target fails at startup rather than falling back to a squashed painting.

Accepted drawback: the mixin only runs in the real client, so no test here runs it. `PaintingScrollTest` covers the arithmetic, and the look is checked in the game.
