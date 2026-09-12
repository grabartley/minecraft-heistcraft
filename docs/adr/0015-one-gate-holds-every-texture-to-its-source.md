# ADR 0015: One gate holds every texture to its source

- **Status:** Accepted
- **Date:** 2026-09-12

## Context

[ADR 0014](0014-textures-are-authored-as-palette-mapped-text.md) established that every texture has a palette-mapped text source under `art/` and that the shipped PNG is derived from it. It also left an explicit hole:

> Generating the PNG in a build task would remove the duplication outright and is deliberately not done: it puts an image-writing dependency into the build for one asset. Revisit it once there is a second.

There are now twenty-eight. The first-release style list agreed on [issue #19](https://github.com/grabartley/minecraft-more-doors/issues/19) is nine styles, and each carries two door half-textures and an item sprite, on top of the icon.

`ModIconTest` was written for exactly one asset. It hardcodes one source path, one manifest field, and one scale factor. Copying it nine times, or twenty-seven times, is the failure it was written to prevent, wearing a different hat: the gate stops being the thing that catches drift and becomes another thing that drifts.

The drift itself is not hypothetical. Two artifacts describe every image. Editing `art/block/barn_door_top.sprite.txt` without regenerating `assets/more-doors/textures/block/barn_door_top.png` ships the old pixels behind a diff that claims otherwise, and nothing about the review path would show it.

## Decision

**The gate generalises. Generation stays out of the build.**

`art/` gains a directory per texture kind, matching where the PNG lands:

| Source | Shipped |
|---|---|
| `art/block/<name>.sprite.txt` | `assets/more-doors/textures/block/<name>.png` |
| `art/item/<name>.sprite.txt` | `assets/more-doors/textures/item/<name>.png` |
| `art/icon.sprite.txt` | `assets/more-doors/icon.png`, scaled 16x |

`DoorStyleResources` in the test source set resolves, for one style name, every file that style must ship: its blockstate, its eight block models, its item model, its recipe, its loot table, and its three sprite-source-to-PNG pairs. `DoorStyleResourcesTest` runs it once per entry in `ModDoors.DEFINITIONS`, so the gate's coverage is derived from the style list rather than maintained alongside it. Adding a style to that list and forgetting its loot table fails the build naming the missing path, which is the quiet failure [ADR 0008](0008-one-registration-site-per-door-style.md) is built around avoiding.

The pixel comparison is the same one `ModIconTest` does, lifted into `DoorStyleResources.firstPixelMismatch` and reported as the first differing coordinate rather than an assertion count. `ModIconTest` keeps its own path because the icon is the one asset that is scaled on the way out, and folding a 16x scale into the general case to serve one file would make the general case worse.

**Generation is still the `item-sprite` skill's `sprite.py`, run by hand.** A Gradle task was considered again and rejected again, for a different reason than last time. `ImageIO` is in the JDK, so the dependency argument from ADR 0014 no longer holds. The argument that does hold is that a build task writing into `src/main/resources` makes `./gradlew build` mutate tracked files, so a clean checkout can come back dirty and CI cannot tell a stale texture from a fresh one. A gate that only reads is the honest shape: it fails, a human regenerates, and the regeneration is a reviewable diff like everything else.

## Consequences

Adding a style adds one list entry and its files, and the gate tells the author exactly which files are missing. Editing a texture without regenerating fails at the first wrong pixel, naming the file and the coordinate.

The drawbacks accepted:

- **Regeneration is still manual, and still depends on tooling outside this repository.** The gate catches a forgotten regeneration, but only after the fact, and only if the tests are run. It cannot regenerate for the author.
- **The gate knows the resource layout, so a Minecraft version that moves it breaks the test rather than the mod.** `data/<mod>/recipe` and `data/<mod>/loot_table` are 1.21 spellings, and both were renamed from their plural forms within living memory. That coupling is deliberate: a silent move is worse than a loud one.
- **Completeness is not correctness.** The gate proves a blockstate file exists and that its thirty-two variants name models that exist. It does not prove the door looks right, that the recipe is craftable, or that the texture reads at hotbar size. Those stay with gametests and with a human looking at the screen.
