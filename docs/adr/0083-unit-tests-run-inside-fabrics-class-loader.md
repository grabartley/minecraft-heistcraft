# ADR 0083: Unit tests run inside Fabric's class loader

- **Status:** Accepted
- **Date:** 2026-12-02
- **Amends:** [ADR 0042](0042-unit-tests-need-set-registry-key-widened.md)

## Context

Unit tests ran in a plain JUnit JVM against the named Minecraft jar. Yarn's names split some of Minecraft's packages, so calls that are legal in the real game failed there. [ADR 0042](0042-unit-tests-need-set-registry-key-widened.md) worked round the first failure with an access widener entry and let `MinecraftBootstrapExtension` swallow the `VerifyError` that came later. Anything bootstrap set up after that error was out of reach, so tests could not build an `ItemStack` or touch `Items` or `EntityType`. [ADR 0046](0046-recipe-viewers-show-special-crafting-as-worked-examples.md) and [ADR 0077](0077-a-structure-is-walked-by-a-body-not-a-grid.md) both record designs shaped by that limit.

Fabric ships `fabric-loader-junit`, which starts the unit test JVM through Fabric Loader. Loader applies the same package access fix it applies to a development launch, so the named jar behaves like the real game. Nightborn, the newest mod in this family, already tests this way.

## Decision

The `test` source set depends on `net.fabricmc:fabric-loader-junit` at the Loader version the mod builds against. `Bootstrap.initialize()` finishes there, so those tests can use everything bootstrap sets up.

The `clientTest` source set stays on plain JUnit. Its classpath carries the compile-only API jars for JEI and EMI and a second copy of Loader that Mod Menu brings in. Loader refuses to start with two copies of itself, and with one it loads the EMI API jar as a mod and fails on mixins that jar does not contain. So client tests still need the `setRegistryKey` widener entry from ADR 0042, and `MinecraftBootstrapExtension` still lets the `VerifyError` pass. It now catches that one error only, so any other bootstrap failure fails the tests.

There is still no running world in a unit test. World-bound behaviour stays in gametests, and decisions are pulled out into pure helpers that unit tests cover.

## Consequences

Unit tests can load vanilla items, blocks and entity classes. New tests no longer need a fake where a real `ItemStack` would do.

The tools modules under `tools/` keep plain JUnit. They do not load Minecraft, so they have nothing to gain from Loader.

Accepted drawbacks: the two test source sets start Minecraft in different ways, and a client test still cannot touch `Items` or `EntityType`. Every unit test run now starts Loader, which reads `fabric.mod.json` and needs each mod it depends on to be on the test classpath. A dependency declared there and missing from Gradle fails the whole suite rather than one test. The tests written round the old limit, such as the fake stacks in the recipe viewer examples and the shape table in `BlockShapes`, still work and are not rewritten here.
