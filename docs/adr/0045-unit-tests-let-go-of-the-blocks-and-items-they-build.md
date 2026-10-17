# ADR 0045: Unit tests let go of the blocks and items they build

- **Status:** Accepted
- **Date:** 2026-10-17

## Context

The unit test JVM needed 1 GB once the curtain, automatic door, vault door, and drawbridge were added ([ADR 0044](0044-a-heavy-door-is-one-leaf-drawn-turning-about-its-hinge.md)). A heap histogram taken during `./gradlew test` showed far more door blocks alive than any one test needs: about 464,000 live block states at peak, 87 live mod door blocks, and 90 live lock items, against roughly 27,000 block states for vanilla alone.

The cause is in Minecraft, not in the mod. Every `Block` and `Item` constructor calls `createEntry` on its registry. While a registry is not frozen, `SimpleRegistry.createEntry` stores the new object in its `intrusiveValueToEntry` map, a strong map that is only dropped when the registry is frozen. The game freezes its registries at the end of startup. The unit tests never do: [ADR 0042](0042-unit-tests-need-set-registry-key-widened.md) explains that `Bootstrap.initialize()` stops with a `VerifyError` before that point. So every block and item a test built stayed reachable from `Registries.BLOCK` and `Registries.ITEM` until the JVM exited, together with every block state each door owns.

Freezing the registries is not an option. Tests build blocks and items on purpose, and a frozen registry refuses to.

## Decision

`MinecraftBootstrapExtension` takes a snapshot of the block and item holder maps before each test class and, after the class, removes every holder the class added. `IntrusiveHolders` does the snapshot and the removal. `more-doors.accesswidener` makes `SimpleRegistry.intrusiveValueToEntry` accessible so it can.

This is the same thing the game does at freeze time, done per test class. A block keeps its own registry entry, so a block a test still holds keeps working after its holder is removed from the map.

The `test` task no longer raises the heap.

## Consequences

With the release in place, the same histogram during `./gradlew test` peaks at about 99,000 live block states, 22 mod door blocks, and 5 lock items, which is one registered set plus whatever the running class builds. The suite passes at the default heap.

Accepted drawbacks: the widener entry ships in the mod and applies at runtime, where nothing uses it. A block built in one test class and registered into a real registry in a later class would fail, because its holder is gone by then. No test does this, and a test that tried would fail loudly rather than pass by accident.
