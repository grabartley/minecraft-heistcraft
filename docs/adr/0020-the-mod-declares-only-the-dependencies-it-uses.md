# ADR 0020: The mod declares only the dependencies it uses

- **Status:** Accepted
- **Date:** 2026-09-13
- **Amended by [ADR 0034](0034-a-sliding-door-is-drawn-by-one-block-entity-and-felt-in-quarters.md):** the sliding door shipped without GeckoLib, so the library did not come back with it.
- **Amended by [ADR 0084](0084-enemies-and-moving-props-are-geckolib-models.md):** GeckoLib is required again for enemies and moving props, and the `suggests` block is gone.

## Context

This mod was scaffolded from a shared template and inherited the template's dependency block. Nothing since had checked whether each declared dependency is used, and four places can drift apart independently:

| Location | What it controls |
|---|---|
| `fabric.mod.json` `depends` | Hard requirement. The loader refuses to start without it |
| `fabric.mod.json` `suggests` | Optional. Surfaced to the player as a recommendation |
| `build.gradle` dependencies | Whether the library is compiled against, present at runtime, or bundled |
| `build.gradle` `modrinth` block | `required.project` / `optional.project`, which drives what a launcher installs alongside the mod |

None of those four is user-facing documentation, and `README.md` had no dependencies section at all.

The audit found one dependency and one omission.

**GeckoLib was declared in four places and used in none.** `modImplementation` in `build.gradle`, a hard `depends` entry, `required.project` in the Modrinth block, and its own Maven repository. There is no `GeoItem`, no `GeoBlockEntity`, no renderer, no `software.bernie` import, and no `.geo.json` or `.animation.json` asset anywhere in the repository.

**Mod Menu was the opposite.** Its entrypoint is declared and it was absent from `suggests`, so a player was never told the mod integrates with it at all. The screen that entrypoint will host is not built yet, so Mod Menu currently buys a player the mod's listing and nothing more. It is suggested anyway, because the entrypoint is declared and the screen lands against it rather than alongside a second declaration.

## Decision

**A dependency is declared where it is used, and nowhere else.**

GeckoLib is removed from all four declarations and its Maven repository with them. Mod Menu joins `suggests`, and Mod Menu, JEI and EMI join the Modrinth block as `optional.project`, so a launcher offers them rather than forcing them.

The resulting shape:

| Dependency | Declared as | Needed on |
|---|---|---|
| Fabric Loader, Minecraft, Java 21 | `depends` | Client and server |
| Fabric API | `depends`, Modrinth `required` | Client and server |
| Mod Menu | `suggests`, Modrinth `optional` | Client |
| JEI | `suggests`, Modrinth `optional` | Client |
| EMI | `suggests`, Modrinth `optional` | Client |

Fabric API is the only library the mod genuinely cannot start without. It is used from the main source set for command registration, networking, and the creative tab, and from the client source set for render layers, so it is needed on both sides and its `depends` entry is honest.

The three optional ones are compiled against with `modCompileOnly` and referenced only from `src/client/java`, which `verifyMainSourceSideSafety` already enforces. A dedicated server never loads that code, and `suggests` never blocks a boot, so none of them reaches a server that does not want it.

## Why removing GeckoLib rather than keeping it for later

Two features on the board plan to use it: the sliding door's model and slide animation, and the lockpicking player animation. Keeping the declaration would save re-adding four lines when those land.

It is removed anyway, because the cost is paid by players and the saving is paid by us. A hard `depends` on an unused library forces every player to install it for nothing and refuses to load the mod when they have not. That is a worse first-release experience than a four-line diff is a maintenance burden, and the library comes back with the feature that needs it, in the same change, where its version constraint can be chosen against code that actually calls it rather than inherited from a template.

This has one consequence worth naming: it removes the assumption that a 3D model is available for free. The saloon door added alongside this decision is built from vanilla block model JSON rather than a GeckoLib model, and that is the right shape for it regardless, because a saloon leaf is a static box at three rotations rather than an animated rig.

## On environment scoping

`depends` is not environment-scoped. A library used only by client code still forces a dedicated server to install it before the server will boot, which is why a client-only integration must never sit there. That constraint did not bite here: the only hard dependency after the audit is Fabric API, which both sides use.

The inverse trap is the one to watch when this is revisited. Dropping a genuinely client-required library out of `depends` turns a clear "you need X" loader message into a class-loading crash on clients, which is worse for the player even though it looks tidier in the manifest. If a future client-only hard dependency appears, the answer is to accept the server-side install rather than to hide it.

## Consequences

Players installing the mod need Fabric API and nothing else. Servers boot with Fabric API alone. The Modrinth listing now matches the manifest instead of over-stating what is required.

The drawbacks accepted:

- **Nothing gates the four locations against each other.** The reconciliation is a point-in-time audit, not a test. A future dependency can be added to `build.gradle` and forgotten in `fabric.mod.json`, and the only thing that would catch it is CI's dedicated-server smoke boot, and only when the missing piece breaks the boot.
- **A test was considered and rejected.** Gating this would mean parsing `build.gradle` and `fabric.mod.json` as text, which is source scanning rather than a behavioural test, and would encode the Gradle DSL's spelling into the test suite. CI already boots a dedicated server with only what the manifest declares, which is the real check that the declarations are sufficient. Nothing proves they are minimal.
- **The GeckoLib version constraint is lost.** `>=4.7` was the version the template picked. When an animated feature lands, that number is chosen again from scratch.
