# More Doors

A Fabric mod for Minecraft 1.21.1.

Expands the door types available in Minecraft with new sizes, styles, and interactions.

## Features

[`docs/prd.md`](docs/prd.md) is the full statement of what the mod does and deliberately does not do.

- Sliding doors
- 3, 4, and 5 block high doors
- 2, 3, 4, and 5 block wide doors
- More door styles and variants
- Locks and keys
- Knocking on doors and doorbells

## Development

Gradle + Fabric Loom toolchain with Spotless formatting, Checkstyle, JaCoCo coverage, Fabric GameTest, and CI/CD via GitHub Actions, sharing the workflow of [minecraft-dogs-unleashed](https://github.com/grabartley/minecraft-dogs-unleashed).

- `./gradlew check` runs formatting, unit tests, side-safety verification, and the no-comments gate
- `./gradlew runClient` launches the dev client
- `./gradlew runGametest` runs the in-game test suite
- `./gradlew runClient -Precipe_viewers=true` adds JEI and EMI to the dev client; they are left out by default so their overlays stay out of screenshots

Textures are authored as palette-mapped text under [`art/`](art/) and generated into PNGs, so an image change reviews as a diff rather than an opaque binary. [`docs/adr/0014`](docs/adr/0014-textures-are-authored-as-palette-mapped-text.md) covers the format and why.

## Documentation

- [`docs/prd.md`](docs/prd.md) states what the mod is: its use cases, permissions, and non-goals
- [`docs/standards.md`](docs/standards.md) covers the engineering standards shared across these mods
- [`docs/adr/`](docs/adr/) records the architecture decisions behind this mod and the reasoning for each
