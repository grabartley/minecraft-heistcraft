# Structure generator

This Gradle module writes every vault heist template, every village hideout, and their worldgen data under `src/main/resources/data/heistcraft`. It also adds the audit exemption and the paved entrance to the five village locksmith shops. A generated file is never edited by hand. Change the Java that builds it and run the generator again.

The module is plain Java with no Minecraft dependency. It is not part of the mod jar. You only need the JDK the mod already uses.

## Tasks

Both tasks are in the `heistcraft tools` group, so `./gradlew tasks --group "heistcraft tools"` lists them. Neither takes any parameters, and both find the repo's files themselves, so they work from any folder.

### generateStructures

```bash
./gradlew :tools:structures:generateStructures
```

Writes every generated file:

| Folder under `src/main/resources/data/heistcraft` | What is in it |
|---|---|
| `structure/vault/` | Every vault template (`.nbt`) |
| `structure/village/<biome>/hideout.nbt` | The five village hideouts |
| `structure/village/<biome>/locksmith_shop.nbt` | The five locksmith shops, read from the repo and patched |
| `worldgen/structure/`, `worldgen/structure_set/`, `worldgen/template_pool/vault/`, `worldgen/processor_list/vault/` | Each vault's structure, placement, pools and weathering |
| `tags/worldgen/structure/`, `tags/worldgen/biome/has_structure/` | The structure and biome tags |
| `heistcraft/vault_type/` | Each vault's facts: lock metals, survey prices, Seals, failsafe and advancements |

It builds everything in `tools/structures/build/structures-generate/` first, then copies into `src` only the files whose content changed. A template counts as changed when its decoded NBT differs, so different gzip bytes alone never touch a file. A file in `structure/`, `worldgen/`, `tags/worldgen/` or `heistcraft/vault_type/` that no code writes any more is deleted, so hand-made files cannot live in those folders. When it finishes it prints `Generated <n> files, rewrote <k> and deleted <m>.`

It fails, with the missing keys listed and nothing in `src` changed, if a lore book or notice sign uses a translation key that `src/main/resources/assets/heistcraft/lang/en_us.json` does not have:

```
lore keys missing from en_us.json: book.heistcraft.lore.bank.manager.page2
```

### checkStructures

```bash
./gradlew :tools:structures:checkStructures
```

Builds everything into `tools/structures/build/structures-check/` and compares it with the repo. It changes nothing in `src`. On success it prints `Generated files match what ships.` Otherwise it fails and prints one line per problem:

| Line | Meaning |
|---|---|
| `differs: <path>` | The generator writes something different from the file in the repo |
| `not shipped: <path>` | The generator writes a file the repo does not have |
| `not generated: <path>` | A file sits in `structure/`, `worldgen/`, `tags/worldgen/` or `heistcraft/vault_type/` that no code writes |
| `lore keys missing from en_us.json: ...` | As for `generateStructures` |

`./gradlew check` runs this task, so CI fails if a generated file and its code are out of step. It is skipped when the generator, the files it checks and `en_us.json` are all unchanged. To fix any failure other than a missing lore key, run `generateStructures` and commit what it changed.

## Making a change

1. Edit the builder for the structure in `src/main/java/com/grahambartley/heistcraft/tools/structures/vaults/`. Parts shared by several structures live in `decor/`, the vault room jacket and pools in `world/`, and each vault's placement and biomes in `data/`.
2. Run `./gradlew :tools:structures:generateStructures`.
3. Look at the changed files with `git status`. Load the template in the dev client to see it, with a structure block or `/place template heistcraft:<path>`.
4. Run `./gradlew :tools:structures:test :tools:structures:checkStructures` and commit the code and the generated files together.

## Layout

| Package | What it holds |
|---|---|
| `nbt` | The NBT reader and writer |
| `files` | Writing the output folder, the indented JSON format the worldgen files use, and the shipped-file diff |
| `template` | The template being built, block states, fence and wall connections, and saving to NBT |
| `decor` | Shared parts: doors, roofs, stairs, books, signs, furnishing, vault fixtures such as markers, boxes and lamps, and the lore key check |
| `world` | The reinforced jacket around a vault room, template pools, and room sockets |
| `data` | Each vault's facts, structure, placement, biome tags and processor lists |
| `vaults` | One package per structure: `waystation`, `customs`, `mint`, `bank`, `reserve`, `treasury`, `hideout` and `village` |

## Room sockets

A vault's interior can be rolled from rooms that share one doorway and one size. A room socket is a pool at `vault_rooms/<vault>/<socket>`, built with `RoomSocket`. Every template in it is one variant, and the pools of one vault form a group: each roll puts the vault room, any template named `vault_room` or starting with `vault_room_`, in exactly one socket of the group. A socket needs at least three variants, all with the same blocks on every outside face, and at least two sockets of a group must offer the vault room. Every room marks at least one deposit box spot and one to three guard posts. `RoomSocket.check` refuses a pool that breaks any of these before anything is written.

Mark what a roll can change inside a variant:

| Spot | How to mark it | What a roll does |
|---|---|---|
| Box | An ordinary `deposit_box` | Keeps enough boxes to land within two of the vault's `deposit_boxes`, never fewer than two, and turns the rest to air. Top and bonus boxes always stay |
| Guard post | Any `vault_marker` whose kind ends in `_post` | Fills six in ten posts across the structure, rounded up |
| Patrol route | `VaultFixtures.route(t, x, y, z, patrol, route)` | Keeps one route for each patrol number |

Tripwires, bells, bell pulls and lamps in a variant are fixed parts of that variant. The structure audit walks every variant of every socket, and 256 rolls for each vault type. The site check on real terrain walks one roll for each socket the vault room can stand in.

## Lore books

Call `Books.loreLectern(t, x, y, z, facing, place, slug, title)` to put a two page book on a lectern, or add a page count as the last argument. Its text comes from `book.heistcraft.lore.<place>.<slug>.title` and `.page1` onward in `en_us.json`. Use `Books.loreBook` alone for a book in a chest or other container, and add the keys it collects to the template with `addLoreKeys`. `Books.notice` does the same for a sign, with `sign.heistcraft.notice.<place>.<slug>.line1` onward. The generator fails if one of those keys is missing.

## Exemptions from the structure audit

A template can be excused from one audit rule at one position, with a reason, by calling `t.exempt(x, y, z, "RULE", "reason")`. The reason is stored in the template as `audit_exemptions`. Use it only when a rule is wrong for that spot, and fix the structure in every other case. The audit fails on an exemption that excuses nothing, so tag only the exact position and rule that fire, and remove the tag when the fault goes away. See [`docs/design/vault-heists.md`](../../docs/design/vault-heists.md) for the rules.
