# ADR 0022: A texture is a PNG and nothing else

- **Status:** Accepted
- **Date:** 2026-09-13
- **Supersedes:** [ADR 0014](0014-textures-are-authored-as-palette-mapped-text.md) in full, and the source-comparison half of [ADR 0015](0015-one-gate-holds-every-texture-to-its-source.md)
- **Amended by [ADR 0040](0040-a-style-may-draw-vanilla-textures-by-reference.md):** the textures a style must ship are now read from its models rather than named as twelve per style

## Context

[ADR 0014](0014-textures-are-authored-as-palette-mapped-text.md) decided that every texture is authored as a palette-mapped text file under `art/` and the shipped PNG is generated from it, so an image change reviews as a readable diff instead of "Binary file changed". [ADR 0015](0015-one-gate-holds-every-texture-to-its-source.md) accepted that this makes two artifacts describe every image, and answered the drift that creates with a test gate: `ShippedSprite` reparsed each source, decoded its PNG, and failed at the first differing pixel.

Both records are sound on their own terms, and the gate does what it says. What has changed is the weight of the thing being traded for.

At the time of 0014 there was one asset. At the time of 0015 there were twenty-eight. There are now a hundred and thirty-three, because a door style ships twelve block textures rather than two once a leaf is sliced by segment and column. The cost of the second artifact scales with that number, and three things about it did not improve as it grew:

**The generator is not in this repository.** ADR 0014 listed this as a drawback and 0015 restated it: regeneration is `sprite.py` from the `item-sprite` skill, run by hand. A contributor who clones this repository has the sources, the gate, and no way to turn one into the other. The gate can tell them a PNG is stale; nothing in the repository can make it fresh. A pipeline whose middle step lives somewhere else is not a pipeline.

**The gate only reads.** That was the right call in 0015, and it stays the right call there: a build task writing into `src/main/resources` makes `./gradlew build` mutate tracked files. But it means the gate's answer to a texture edit is always the same, after the fact, and always requires the out-of-repo step to resolve. Its value is entirely in catching a mistake the two-artifact scheme creates.

**The readable diff went first.** A 16x16 item sprite reviews well as forty lines of text. The twelve block textures a style ships are slices of one 16x32 leaf, as 0015 itself records, so an edit that matters lands across several files and none of them shows the thing being judged. Nobody reviewing this mod's textures has reached a decision by reading a `.sprite.txt`. Every one of them was reached by looking at doors in a screenshot, which is also how the one defect 0015 documents, two stacked frames with a seam, was found.

## Decision

**The PNG under `src/main/resources/assets/heistcraft/` is the texture. There is no other representation of it in this repository.**

`art/` is deleted, along with `PaletteSprite`, `ShippedSprite`, `ItemArt`, and their tests in the test source set. Textures are produced by whatever tool suits the asset, and what lands in the repository is the image itself.

The completeness half of ADR 0015's gate stays, and stays derived from `ModDoors.DEFINITIONS`. `DoorStyleResources.requiredFiles` still names every file a style must ship, now resolving its twelve block textures and its item texture directly rather than as one half of a source-to-PNG pair. Adding a style and forgetting a texture still fails the build naming the missing path. Everything else 0015 lists under "What the gate covers" is untouched: the blockstate and its variants, the models, the recipe and its unlock advancement, the loot table, the readable name, and the tag memberships.

`ModIconTest` keeps the two assertions that do not need a source: the manifest declares an icon, and the file it declares decodes at the size every mod in this family ships.

## Consequences

One artifact describes each image, and it is the one the game loads. A texture change is a change to the file that ships, needing no second edit and no tool outside the repository, and it cannot be stale because there is nothing for it to be stale against.

The drawbacks accepted:

- **A texture change reviews as an image, not as a diff.** This is exactly what ADR 0014 set out to avoid, and the objections it raised are all still true: GitHub shows the new state rather than the change, `git log -p` is unreadable, and two edits to one texture do not merge. What has changed is the assessment of how much that costs against maintaining a hundred and thirty-three duplicate files by hand.
- **Nothing checks that a texture is correct, only that a declared style ships one.** The gate never checked correctness, but comparing against a source did catch a forgotten regeneration, which was a real class of mistake. That class of mistake no longer exists, because there is nothing to regenerate; what replaces it is the ordinary risk of a wrong image being committed, caught by looking at it.
- **The twelve lock, key, keyring and lockpick textures are ungated until their items register.** Completeness is derived from `ModDoors.DEFINITIONS`, so it reaches exactly the door styles. Those twelve item textures ship ahead of the items that will use them and are referenced by no model, no registration, and no test, so deleting one is silent. They are deliberately not held by a hand-written list of expected names: that list would be the same second source of truth this record deletes, kept in step by the same manual discipline, for assets that get a real gate the moment [ADR 0008](0008-one-registration-site-per-door-style.md)'s one registration site names them.
- **The sliced-leaf rule from ADR 0015 loses its written home in the texture files.** A style is still one 16x32 leaf cut into segments, and an edit to one slice that ignores the others still reintroduces the seam. That constraint now lives in this record and in review, not in adjacent text files a reviewer might notice.
- **Reintroducing text sources later means writing the generator into the repository.** Reversing this is not a matter of restoring `art/` from history, because the sources would be stale the moment any texture changed. That is the honest price of the reversal and is preferable to keeping the scheme alive on the chance it is wanted.
