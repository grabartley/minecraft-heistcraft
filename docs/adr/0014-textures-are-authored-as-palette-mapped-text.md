# ADR 0014: Textures are authored as palette-mapped text

- **Status:** Accepted
- **Date:** 2026-09-11
- **Superseded by [ADR 0022](0022-a-texture-is-a-png-and-nothing-else.md):** every texture this repository ships is a PNG and has no text source.

## Context

The mod icon is the first image this repository has ever shipped. Every texture the roadmap calls for comes after it: door textures and item sprites for every style in [issue #20](https://github.com/grabartley/minecraft-more-doors/issues/20), lock and key sprites per metal tier, keyring and lockpick sprites, and the doorbell. Whatever convention the icon establishes is the one all of them inherit, so it is worth deciding once rather than per asset.

The default is to commit a PNG. A PNG is opaque to every tool in the review path. GitHub renders it as an image with no diff, so a reviewer sees the new state and never the change. `git log -p` shows a wall of base64. Two people editing the same texture conflict irreconcilably, because there is no merge for a binary blob. Worst of all, the editable source, the layered file the artist actually worked in, either lives outside the repository where it drifts or gets committed alongside as a second binary nobody can read either.

The alternative is to make the texture's source a text file and derive the PNG from it. A palette block names each colour, the art is one character per pixel, and the whole asset reviews as an ordinary diff where moving a pixel shows up as a changed character on a numbered line.

## Decision

Every texture this repository authors has a palette-mapped text source under `art/`, and the shipped PNG is generated from it.

`art/icon.sprite.txt` is the first. The format is the `item-sprite` skill's, and `PaletteSprite` in the test source set implements the same grammar so the gate accepts every source that skill produces:

| Line | Meaning |
|---|---|
| `# canvas = N` | Canvas size, defaulting to 16 when absent |
| `# k = RRGGBB` | Palette entry, single-character key, optional `#` prefix, optional trailing reader note |
| `# k = RRGGBBAA` | The same carrying an explicit alpha |
| `# anything else` | Ignored, so the file can carry prose |
| Any other line | One row of art, one character per pixel |
| A blank line | Dropped before and after the art, kept inside it as a fully transparent row |

`.` and `` (space) are transparent without being declared, and a row shorter than the canvas is transparent past its end. Everything else is refused rather than coerced, so an asset that is quietly wrong cannot ship looking almost right: a multi-character key, a value that is not exactly 6 or 8 hex digits, a canvas that is not a positive whole number, a row wider than the canvas, a row count that disagrees with the canvas, and any character in the art with no palette entry.

`art/` sits outside `src/main/resources/` deliberately. Resources are packaged into the jar, and the source text is a development artifact players have no use for. The generated PNG goes to `assets/more-doors/icon.png`, matching where every other mod in this family keeps its icon.

Regenerate it with the `item-sprite` skill's converter, then scale by nearest neighbour onto the shipped path:

```
python3 <item-sprite skill>/templates/sprite.py build art/icon.sprite.txt icon32.png
python3 -c "from PIL import Image; Image.open('icon32.png').resize((512, 512), Image.NEAREST).save('src/main/resources/assets/more-doors/icon.png')"
rm icon32.png
```

`ModIconTest` compares the result byte for byte, so a run that skips the scale or writes to the wrong path fails the build rather than shipping quietly.

The icon is authored on a 32x32 canvas and scaled 16x to the 512x512 that ships, rather than the 128x128 [issue #73](https://github.com/grabartley/minecraft-more-doors/issues/73) first proposed. 512 is what the rest of this family ships and what Modrinth wants for a project icon, and because the scale is a whole multiple of the canvas the extra size costs nothing in fidelity. 32 is where the icon is actually judged: it is roughly the size Mod Menu draws in its list, which is where players see it far more often than anywhere else, and authoring there means the pixel grid lands 1:1 on the pixels the player sees. Authoring at 512 and hoping it survives the downscale gets that backwards, and detail that only resolves at 512 is detail nobody sees. Nearest neighbour keeps the grid crisp rather than blurring it, which is both the Minecraft idiom and the only scale that round-trips exactly.

## Consequences

A texture change reviews like a code change. A reviewer can see which pixels moved, `git blame` attributes individual rows, and two edits to different parts of the same sprite merge.

The drawbacks accepted:

- **Two artifacts describe one image, so a test has to hold them together.** Editing the source without regenerating the PNG would otherwise ship the old image behind a diff claiming otherwise, which is the same silent-drift failure [ADR 0013](0013-a-linter-forbids-comments-rather-than-a-formatter-stripping-them.md) guards against in the comment gate. `ModIconTest` closes it by comparing every one of the 262144 shipped pixels against the source, and by resolving the PNG through the `icon` field in `fabric.mod.json` so a manifest pointing at a missing file fails too. Generating the PNG in a build task would remove the duplication outright and is deliberately not done: it puts an image-writing dependency into the build for one asset. Revisit it once there is a second.
- **The generator lives in a skill, not in the repository.** The command above depends on tooling this repository does not own. The format is simple enough to reimplement, and `PaletteSprite` already reads it, but writing the PNG still needs the skill or an equivalent.
- **This does not extend to everything.** A palette-mapped grid is the right shape for pixel art at sprite and icon sizes. It is the wrong shape for a painted illustration, for the Modrinth gallery imagery, and for anything with a gradient or more colours than a reader can hold in their head. Other mods in this family ship painted icons produced outside their repositories, and nothing here forbids replacing this one the same way. GeckoLib models and their UV textures are covered by the `geo-prop` path instead.
- **Colour choice happens in hex, not in a colour picker.** Getting a ramp right takes more passes this way, and the only honest check is rendering the file and looking at the image. Reading the text is not verification: the eye cannot integrate a character grid into a shape.
