# ADR 0042: Unit tests need `setRegistryKey` widened

- **Status:** Accepted
- **Date:** 2026-10-01
- **Amended by [ADR 0083](0083-unit-tests-run-inside-fabrics-class-loader.md):** the `test` source set now starts through Fabric Loader. This record still holds for `clientTest`.

## Context

Unit tests call `Bootstrap.initialize()` in a plain JUnit JVM, with the named Minecraft jar that Loom builds on the classpath. Fabric Loader is not running.

During bootstrap, `SimpleRegistry.add` in `net.minecraft.registry` calls `RegistryEntry$Reference.setRegistryKey` in `net.minecraft.registry.entry`. Minecraft declares that method package-private. In the obfuscated game, and in the intermediary names a production Fabric launch uses, both classes sit in one package, so the call is legal. Yarn's names put them in two packages, so in the named jar the same call is an `IllegalAccessError`.

Fabric Loader handles this for its own launches. Its `FabricTransformer` runs `PackageAccessFixer` over Minecraft classes, which makes every member that is not private public. It only does this when `MappingConfiguration.requiresPackageAccessHack()` is true: when the target namespace is `named`, which is the development runtime, or when the fix-package-access system property is set. A production launch never needs it.

A plain JUnit run gets neither the shared package nor Loader's fix. Without help, `Bootstrap.initialize()` fails while registering the first registry entries, and every test that touches registries fails with it. Removing the entry made 165 unit tests fail, each traced back to that `IllegalAccessError`.

## Decision

`heistcraft.accesswidener` makes `RegistryEntry$Reference.setRegistryKey` accessible. Loom applies the widener to the named Minecraft jar it puts on the compile and test classpaths, so registry setup completes in unit tests.

Bootstrap still does not finish. Later in `Bootstrap.initialize()`, verifying `MobEntity` throws a `VerifyError` for a protected access that the same package split breaks. By then the registries the tests need are populated, so `MinecraftBootstrapExtension` catches and ignores that error.

The widener file carries no comment. This record is where the reason lives, in line with the repository's rule that the source carries no comments.

## Consequences

Unit tests can build real blocks, items, and registries without a running game. They cannot rely on anything bootstrap sets up after the `VerifyError`.

Accepted drawbacks: the entry also ships in the mod's widener and applies at runtime, where it is not needed. That is harmless, since the method is already reachable in production and Loader's fix already widens it in development. The reason for the entry is not visible from the widener file itself, so anyone removing it should read this record first.
