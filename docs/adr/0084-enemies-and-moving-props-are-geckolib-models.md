# ADR 0084: Enemies and moving props are GeckoLib models

- **Status:** Accepted
- **Date:** 2026-12-02
- **Amends:** [ADR 0020](0020-the-mod-declares-only-the-dependencies-it-uses.md)

## Context

[ADR 0020](0020-the-mod-declares-only-the-dependencies-it-uses.md) removed GeckoLib because nothing used it, and said it would come back with the first feature that needed it. The mod has since grown vault enemies and props that move, and their models and animations are posed in Java. That is slow to change and hard to review, because the result can only be judged in the running game.

The other mods in this family make every mob and moving prop as a Blockbench project with GeckoLib clips, and review renders before going in game. The first release of this mod needs its enemies and props brought to the same bar.

ADR 0020 also listed Mod Menu, JEI and EMI under `suggests` in `fabric.mod.json`. Nightborn supports the same three mods without declaring them, and the family's standards now describe it that way.

## Decision

GeckoLib is a required dependency again. It is declared in `gradle.properties`, `build.gradle`, `fabric.mod.json`, and as a required project on Modrinth and CurseForge. New enemies and moving props are GeckoLib models with clips authored in Blockbench. Existing ones move over in their own issues.

Doors do not use GeckoLib. A door is a generated block model for its leaf size and plays a clip sampled from a Blockbench animation, as [ADR 0081](0081-every-door-plays-a-blockbench-clip.md) records.

The `suggests` block leaves `fabric.mod.json`. Mod Menu, JEI and EMI stay optional on Modrinth and CurseForge, where a launcher can offer them, and the mod still loads and runs with none of them installed. `verifyNoBundledMods` checks that none of the four mods is packed into the jar.

## Consequences

Enemy and prop art can be made and reviewed out of game, with the same tools and skills as the rest of the family.

Accepted drawbacks: a player has to install GeckoLib from this change on, before any model in the mod uses it. The gap closes when the first enemy moves over, and no version has been released in between. Two ways of drawing things now sit side by side until the existing enemies and props are moved. A player reading the mod list in game is no longer told that the mod works with Mod Menu, JEI and EMI. The README and the store pages say so instead.
