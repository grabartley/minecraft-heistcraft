# ADR 0015: One gate holds every texture to its source

- **Status:** Accepted
- **Date:** 2026-09-12
- **Superseded by [ADR 0022](0022-a-texture-is-a-png-and-nothing-else.md):** the source-to-PNG comparison described below no longer exists. The completeness half of the gate stays as written.

## Context

[ADR 0014](0014-textures-are-authored-as-palette-mapped-text.md) established that every texture has a palette-mapped text source under `art/` and that the shipped PNG is derived from it. It also left an explicit hole:

> Generating the PNG in a build task would remove the duplication outright and is deliberately not done: it puts an image-writing dependency into the build for one asset. Revisit it once there is a second.

There are now twenty-eight. The first-release style list agreed on [issue #19](https://github.com/grabartley/minecraft-heistcraft/issues/19) is nine styles, and each carries two door half-textures and an item sprite, on top of the icon.

`ModIconTest` was written for exactly one asset. It hardcodes one source path, one manifest field, and one scale factor. Copying it nine times, or twenty-seven times, is the failure it was written to prevent, wearing a different hat: the gate stops being the thing that catches drift and becomes another thing that drifts.

The drift itself is not hypothetical. Two artifacts describe every image. Editing `art/block/barn_door_top.sprite.txt` without regenerating `assets/heistcraft/textures/block/barn_door_top.png` ships the old pixels behind a diff that claims otherwise, and nothing about the review path would show it.

## Decision

**The gate generalises. Generation stays out of the build.**

`art/` gains a directory per texture kind, matching where the PNG lands:

| Source | Shipped |
|---|---|
| `art/block/<name>.sprite.txt` | `assets/heistcraft/textures/block/<name>.png` |
| `art/item/<name>.sprite.txt` | `assets/heistcraft/textures/item/<name>.png` |
| `art/icon.sprite.txt` | `assets/heistcraft/icon.png`, scaled 16x |

`DoorStyleResources` in the test source set resolves, for one style name, every file that style must ship: its blockstate, its eight block models, its item model, its recipe, its loot table, and its three sprite-source-to-PNG pairs. `DoorStyleResourcesTest` runs it once per entry in `ModDoors.DEFINITIONS`, so the gate's coverage is derived from the style list rather than maintained alongside it. Adding a style to that list and forgetting its loot table fails the build naming the missing path, which is the quiet failure [ADR 0008](0008-one-registration-site-per-door-style.md) is built around avoiding.

The pixel comparison is the same one `ModIconTest` does, lifted into `DoorStyleResources.firstPixelMismatch` and reported as the first differing coordinate rather than an assertion count. `ModIconTest` keeps its own path because the icon is the one asset that is scaled on the way out, and folding a 16x scale into the general case to serve one file would make the general case worse.

**Generation is still the `item-sprite` skill's `sprite.py`, run by hand.** A Gradle task was considered again and rejected again, for a different reason than last time. `ImageIO` is in the JDK, so the dependency argument from ADR 0014 no longer holds. The argument that does hold is that a build task writing into `src/main/resources` makes `./gradlew build` mutate tracked files, so a clean checkout can come back dirty and CI cannot tell a stale texture from a fresh one. A gate that only reads is the honest shape: it fails, a human regenerates, and the regeneration is a reviewable diff like everything else.

## A door texture is one leaf, cut in half

A door ships as two 16x16 textures, `<style>_top` and `<style>_bottom`, and the obvious way to author them is as two files. That is wrong, and it is wrong in a way that only shows up in the world.

Each half gets its own border, so the finished door carries two complete frames stacked on top of each other with a seam across the middle. It reads as two blocks pretending to be a door rather than as one door occupying two blocks, and no amount of tuning either half separately fixes it, because the defect is the pair.

Every style here is therefore authored as a single 16x32 leaf and sliced: one top rail at the very top, one bottom rail at the very bottom, stiles running the full height, and the panel continuous through the cut. `art/block/<style>_top.sprite.txt` and `..._bottom.sprite.txt` are the two halves of that leaf, and an edit to one that does not respect the other reintroduces the seam. A style that genuinely wants a horizontal division, as the windowed door does, puts it somewhere that is not the halfway line, so it reads as a transom rather than as a join.

The gate cannot catch this. Both halves are individually valid, both match their sources, and the door is still wrong. It took a screenshot of nine doors standing in a row to see it.

## What the gate covers

Completeness is derived from `ModDoors.DEFINITIONS`, so it grows with the style list rather than beside it. Per style: the blockstate and that all thirty-two of its variants name a model that ships, the eight block models, the item model, the recipe, the recipe-unlock advancement, the loot table, the three text sources and the three PNGs generated from them, a readable name in the language file, membership of `minecraft:doors` as both a block and an item, membership of exactly one `mineable/*` tag, and, for exactly those styles whose block state reports as burnable, membership of the `minecraft:wooden_doors` item tag.

Those last two earn their place. A door in neither `mineable/axe` nor `mineable/pickaxe` mines at bare-hand speed, and a door in both is ambiguous. A burnable door missing from the item `wooden_doors` tag is the only wooden door in the game that will not smelt. None of the three throws, none logs, and none is visible in a screenshot.

The burnable rule is derived from the block's own settings rather than from a second list of names, so a style that changes material cannot drift away from its tag.

It is an equivalence rather than a one-way implication, and that holds only while every wooden style is overworld wood. Vanilla's `crimson_door` and `warped_door` are furnace fuel without being burnable, because nether wood does not catch fire. A nether-wood style here would be pushed out of the item tag by this rule and would diverge from vanilla, so the rule needs widening before that style lands, not after.

## Two decisions this records rather than leaves silent

**Recipe-unlock advancements ship.** Without `advancement/recipes/redstone/<style>.json` a recipe never enters a survival player's recipe book, so a style is craftable only by a player who already knows the pattern. The gate requires one per style.

**The hand-openable styles join `minecraft:mob_interactable_doors`. The block tag `minecraft:wooden_doors` is left alone, and the item tag is not.**

These three tags are easy to assume are variations of one another. They are not, and in 1.21.1 one of them does nothing at all:

| Tag | Read at runtime by | Effect |
|---|---|---|
| `#minecraft:mob_interactable_doors` (block) | `OpenDoorsTask` | A villager will open and close it along a path |
| `#minecraft:wooden_doors` (block) | No Java reader | Vanilla includes it inside `doors`, `mineable/axe` and `mob_interactable_doors`, so joining it is shorthand for those three |
| `#minecraft:wooden_doors` (item) | `AbstractFurnaceBlockEntity.createFuelTimeMap` | The item is furnace fuel for 200 ticks |

That second row is the one worth being precise about. Joining the block tag would have been a legitimate one-line shorthand for three of the memberships this mod declares by hand, and it is not chosen because a shorthand that grants `mineable/axe` is wrong for a door this mod might later build out of something that is not wood. Each membership is declared where it is meant, and the gate checks each one.

What the block tag is not is what makes a door zombie-breakable, which is the natural assumption and is wrong. `BreakDoorGoal` inherits from `DoorInteractGoal`, which gates on `DoorBlock.canOpenByHand` and therefore on the style's `BlockSetType`. Every style that a player can open by hand is already breakable by a zombie on hard difficulty, tag or no tag, and that includes the stone ones: a zombie smashes a polished deepslate door exactly as fast as an oak one. That is accepted rather than overlooked. A door is a door, and a style that looked heavy but was not would be a worse lie than one that behaves like its neighbours.

The item tag does have an effect, and the three styles built on `DoorSettings.wood` are in it. They are `.burnable()`, so fire spreads to them like any wooden door; leaving them out of the item tag would have made them the only wooden doors in the game that burn in the world but not in a furnace. `glass_door` is deliberately not in it: its settings are `DoorSettings.glass`, it does not burn, and neither should it smelt.

Gold, netherite, and barred doors are in none of the three. A door no player can open by hand is not one a villager should be walking through either.

## Consequences

Adding a style adds one list entry and its files, and the gate tells the author exactly which files are missing. Editing a texture without regenerating fails at the first wrong pixel, naming the file and the coordinate.

The drawbacks accepted:

- **Regeneration is still manual, and still depends on tooling outside this repository.** The gate catches a forgotten regeneration, but only after the fact, and only if the tests are run. It cannot regenerate for the author.
- **The gate knows the resource layout, so a Minecraft version that moves it breaks the test rather than the mod.** `data/<mod>/recipe` and `data/<mod>/loot_table` are 1.21 spellings, and both were renamed from their plural forms within living memory. That coupling is deliberate: a silent move is worse than a loud one.
- **Completeness is not correctness.** The gate proves a blockstate file exists and that its thirty-two variants name models that exist. It does not prove the door looks right, that the recipe is craftable, or that the texture reads at hotbar size. Those stay with gametests and with a human looking at the screen.
- **It cannot see vanilla.** A shaped recipe that collides with a vanilla one is undetectable from inside this repository, because the vanilla data is in the game jar rather than on the test classpath. One such collision was caught by hand during review, where `barn_door` had claimed spruce door's exact pattern and ingredient. Nothing stops the next one.
- **[ADR 0008](0008-one-registration-site-per-door-style.md) says the mod ships no styles.** That was true when it was written and is no longer. The record stays as written, because a decision record is historical; this line is where that status is superseded.
