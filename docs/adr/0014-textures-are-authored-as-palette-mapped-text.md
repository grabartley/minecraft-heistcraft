# ADR 0014: Textures are authored as palette-mapped text

- **Status:** Accepted
- **Date:** 2026-09-11

## Context

The mod icon is the first image this repository has ever shipped. Every texture the roadmap calls for comes after it: door textures and item sprites for every style in [issue #20](https://github.com/grabartley/minecraft-more-doors/issues/20), lock and key sprites per metal tier, keyring and lockpick sprites, and the doorbell. Whatever convention the icon establishes is the one all of them inherit, so it is worth deciding once rather than per asset.

The default is to commit a PNG. A PNG is opaque to every tool in the review path. GitHub renders it as an image with no diff, so a reviewer sees the new state and never the change. `git log -p` shows a wall of base64. Two people editing the same texture conflict irreconcilably, because there is no merge for a binary blob. Worst of all, the editable source, the layered file the artist actually worked in, either lives outside the repository where it drifts or gets committed alongside as a second binary nobody can read either.

The alternative is to make the texture's source a text file and derive the PNG from it. A palette block names each colour, the art is one character per pixel, and the whole asset reviews as an ordinary diff where moving a pixel shows up as a changed character on a numbered line.

## Decision

Every texture this repository authors has a palette-mapped text source under `art/`, and the shipped PNG is generated from it.

`art/icon.sprite.txt` is the first. Its format is the `item-sprite` skill's: `# key = RRGGBB` palette lines, an optional `# canvas = N` directive, then exactly `N` rows of art where each character is a palette key or `.` for transparent. Anything else, a stray character, a short file, a long row, is an error rather than a silent crop, so an asset that is quietly one pixel wrong cannot ship looking almost right.

`art/` sits outside `src/main/resources/` deliberately. Resources are packaged into the jar, and the source text is a development artifact that players have no use for.

The icon is authored on a 32x32 canvas and scaled to 128x128 by nearest neighbour for `src/main/resources/icon.png`. 32 is where the icon is actually judged: it is roughly the size Mod Menu draws in its list, which is where players see it far more often than anywhere else. Authoring at 128 and hoping it survives the downscale gets that backwards, and detail that only resolves at 128 is detail the player never sees. Nearest neighbour keeps the pixel grid crisp at 4x rather than blurring it, which is both the Minecraft idiom and the only scale that round-trips exactly.

## Consequences

A texture change reviews like a code change. A reviewer can see which pixels moved, `git blame` attributes individual rows, and two edits to different parts of the same sprite merge.

The drawbacks accepted:

- **Two artifacts describe one image, so a test has to hold them together.** Editing `art/icon.sprite.txt` without regenerating the PNG would otherwise ship the old image behind a diff claiming otherwise, which is the same silent-drift failure [ADR 0013](0013-a-linter-forbids-comments-rather-than-a-formatter-stripping-them.md) guards against in the comment gate. `ModIconTest` closes it by parsing the source, scaling it, and comparing every one of the 16384 pixels against the committed PNG, and by resolving the icon through the `icon` field in `fabric.mod.json` so a manifest pointing at a missing file fails too. Generating the PNG in a build task would remove the duplication outright and is deliberately not done: it puts an image-writing dependency into the build for one asset. Revisit it once there is a second.
- **The generator lives in a skill, not in the repository.** Regenerating requires the `item-sprite` skill's `sprite.py`. The format is simple enough to reimplement from the file itself, and the file is self-describing because the palette travels with the art, but it is still a tool the repository does not own.
- **This does not extend to everything.** A palette-mapped grid is the right shape for pixel art at sprite and icon sizes. It is the wrong shape for a photograph, for the Modrinth gallery imagery, and for anything with a gradient or more colours than a reader can hold in their head. GeckoLib models and their UV textures are covered by the `geo-prop` path instead.
- **Colour choice happens in hex, not in a colour picker.** Getting a ramp right takes more passes this way, and the only honest check is rendering the file and looking at the image. Reading the text is not verification: the eye cannot integrate a character grid into a shape.
