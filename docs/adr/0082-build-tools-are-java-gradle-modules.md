# ADR 0082: Build tools are Java Gradle modules

- **Status:** Accepted
- **Date:** 2026-11-05
- **Amends:** [ADR 0077](0077-a-structure-is-walked-by-a-body-not-a-grid.md)

## Context

The vault and hideout templates and their worldgen data were written by a Python generator in `tools/structures`, and CI ran it with `python3`. That made Python a second toolchain next to the JDK, with its own install and its own way of running, and none of its code was covered by the repo's formatting, Checkstyle or unit tests. [Issue #238](https://github.com/grabartley/minecraft-heistcraft/issues/238) moves it to Java under the epic [#237](https://github.com/grabartley/minecraft-heistcraft/issues/237), which removes all Python from the repo.

The generator stays a generator. Some templates are taller than the 48 blocks a structure block can save, and every biome and variant is built from one palette, so building them by hand in game would mean splitting templates and changing the structures.

## Decision

**A build tool is a plain Java Gradle subproject under `tools/`.** It is included from `settings.gradle`, has no Loom and no Minecraft dependency, and is never packed into the mod jar, because the jar only holds the root project's source sets. It is covered by Spotless, the no-comments Checkstyle gate and its own unit tests, like the mod.

**Each tool runs as a task in the `heistcraft tools` group.** `./gradlew tasks --group "heistcraft tools"` lists them, and each module's README says what each task does, what it takes and what it writes.

**The structure generator writes the files it owns and checks them in CI.** `:tools:structures:generateStructures` writes every file under `structure/`, `worldgen/` and `tags/worldgen/`, only rewrites a file whose content changed, and deletes a file there that no code writes any more. `:tools:structures:checkStructures` builds into `build/` and fails on any file that differs, is not shipped, or sits in one of those folders without being generated. `check` depends on it, and it is skipped when neither the generator nor those files have changed. This check covers all three folders, where the Python one only looked for stray files in `structure/vault`.

**The port changed no shipped file.** The Java writes the same decoded NBT and the same JSON bytes as the Python did. That was proved before the Python was deleted, by comparing all 199 files against the shipped ones, which CI had proved match the Python.

**The door model tools follow the same pattern.** The `door-model` skill's Python slicer, edge pull-in, hatch slicer, previews and hardware sheet are the `tools/door-model` module ([issue #239](https://github.com/grabartley/minecraft-heistcraft/issues/239)). So were the door families whose slicing had lived in scripts beside the Blockbench projects, outside the repo. Before the Python was deleted, every family and every preview kind was run through both and compared: slicing byte for byte, previews with their random UUIDs masked, and a re-tinted texture by its decoded pixels. [ADR 0085](0085-a-door-leaf-is-composed-whole-from-a-recipe.md) later replaced the slicer and the family code with the whole-leaf composer, so the slicing tasks no longer exist. These tools write into `assets/` only when run, so no CI check runs them. The JSON reader, the Python-style JSON writer and its float format that both modules need live in a third module, `tools/common`. The gametest failure summary CI prints was the `tools/ci` module. The shared build plugin now provides the same `showGametestFailures` task, so the module is gone.

## Consequences

- A contributor needs only the JDK. CI no longer calls `python3`.
- The JSON writer copies the format of Python's `json.dump` with an indent of two, so the shipped files did not change. A later change may switch to another format, at the cost of rewriting every worldgen file once.
- Template files are compared by decoded NBT, because Java and Python write different gzip headers for the same payload.
