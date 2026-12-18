# ADR 0047: A door is modelled in Blockbench and sliced into cells

- **Status:** Accepted
- **Date:** 2026-10-30
- **Superseded by [ADR 0085](0085-a-door-leaf-is-composed-whole-from-a-recipe.md):** a style with a recipe is composed whole for each leaf size and is not sliced from a project. The slicer itself is gone. The vault door, the vault hatch and the saloon, bookshelf and camouflage doors keep the cell models it wrote, and those files are now their only source.
- **Amended by [ADR 0063](0063-vanilla-materials-draw-vanilla-textures.md):** the hardware sheet is for hardware only, and a door has no painted panel unless vanilla has no equal

## Context

Every door was a three pixel panel with its detail painted on, so a handle, a band of iron, or a vault wheel was a few coloured pixels. That reads as flat next to anything else in a build, and worst on a large door, where the eye has room to notice. [Issue #149](https://github.com/grabartley/minecraft-heistcraft/issues/149) gives every door real geometry.

A door is not one model. A door style ships a block model per cell: three rows, four columns, two hinges, open and shut. Every renderer draws those same models, whether the block renders itself or a block entity moves it. So geometry added to a cell reaches every door path with no renderer change, and geometry is the only part that has to change.

## Decision

**The model of a door lives in one Blockbench project, and a script slices it into cell models.** The project draws a three by three leaf plus a one wide leaf, in hinge space: the hinge is at one end, and the handle at the other. A strap is one long cube. Slicing cuts it at each cell seam, drops the faces the cut leaves inside, and writes one model per cell.

**One leaf covers both hinges, open and shut.** The right hinge is the left hinge mirrored. A door's open model on one hinge is the closed model of the other, turned by its blockstate, so the open models are parent links. No door needs more than two sets of real geometry.

**Metal parts share one sheet.** `door_hardware.png` holds a bevelled swatch per metal, so iron looks the same on every door. Other parts use a vanilla texture by reference, as [ADR 0040](0040-a-style-may-draw-vanilla-textures-by-reference.md) already allows.

**The models stay plain block model JSON.** A part that moves on its own, the vault wheel and bolts and the drawbridge chains, is drawn by the door's block entity on top of the leaf, from the door's existing motion record. No animation library is added, following [ADR 0020](0020-the-mod-declares-only-the-dependencies-it-uses.md).

**Doors are judged at every size outside the game.** A preview builds a door from the exported models at sizes from 1x2 to 5x5 and renders it in the Blockbench renderer. It reads what ships, not the project, so a fault in slicing shows up too.

**A fitted lock says what state it is in by shape.** It is a padlock whose shackle lifts clear of its body when unlocked, so locked and unlocked differ without relying on colour (A11Y-1).

## Consequences

The Blockbench projects live outside this repository, as projects do for every mod in this family, and the repository holds what ships. The slicing and preview tools are Gradle tasks in the `tools/door-model` module, kept out of the mod jar as [ADR 0082](0082-build-tools-are-java-gradle-modules.md) describes, and the `door-model` skill under `.claude/skills` says how to use them. So a contributor has the whole pipeline apart from the projects, which [ADR 0022](0022-a-texture-is-a-png-and-nothing-else.md) showed matters.

The drawbacks accepted:

- **Models are larger.** A plain cell has under ten elements and the busiest have about thirty, where a cell used to have one. Vault doors, drawbridges, and sliding doors redraw theirs each frame. Doors are few in a world, so this is a fair price for how they look.
- **Relief stands outside the door's shape.** Collision and outlines stay the thin panel they always were, so a player's hand can pass through a handle.
- **Easing is drawn, not felt.** Collision follows the motion record's plain progress, while the drawn door eases. At the two ends they agree, and between them the door was already felt only at its ends or in quarters.
