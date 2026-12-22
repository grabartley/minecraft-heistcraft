# ADR 0077: A structure is walked by a body, not a grid

- **Status:** Accepted
- **Date:** 2026-11-01

## Context

Play sessions kept finding structural faults by hand, and the checks that passed never walked a real structure. Test rigs proved that systems work, and the generator's own check flooded a grid with generous rules, so a thirteen block fall counted as a walk and steps that need a jump counted as stairs.

Issue 205 asks for one audit that makes these faults impossible to ship, and it must be honest: a pass has to mean a player can walk it.

Three things had to be decided: how to model a walk, where the block shapes come from, and how to see real terrain from a test server that only has a flat overworld.

## Decision

**A walk moves a real collision box.** The walker holds a box of the body's true width and height, moves it a quarter block at a time, and tests it against block collision shapes. It rises by a real step or a one block jump, falls at most three blocks, and climbs ladders. Stairs, slabs, doors and fences then need no special cases, because their shapes do the work. Reach uses the planning jump of one block. Barriers use the true jump of 1.25 blocks, so each check errs against the structure. A quarter block step and an eighth block step gave the same fault list over every shipped template.

**The template check is plain Java with a table of shapes.** It needs no running game, so it runs in the unit suite. The unit test JVM cannot start Minecraft's block registry, because the class verifier rejects it during bootstrap, so `BlockShapes` holds the shapes as data. `ShapeBookGameTest` compares that table with the real game for every state in every shipped template at every rotation, so the table cannot drift unseen.

**Layouts are assembled by their jigsaws before they are walked**, using the structure's own depth and pools, so a route across pieces is walked for real.

**The real check adds a noise overworld at runtime.** The gametest server's overworld is flat, so beards and slopes never happen there. `AuditOverworld` builds a real overworld dimension in the running test server and adds it to the server's worlds. Sites come from the real placement and grow through normal chunk generation, so what is audited is what a player would find. The Treasury uses the real Nether. The test server also turns structures off in its world options, so the batch turns them on while it runs. Only test code does either, and they need access widener entries on `MinecraftServer` and `GeneratorOptions`.

**Mob paths use the game's own pathfinder.** `VaultMobPaths` asks each mob's navigation for a path, at the mob's real size and with its door rules.

**A known faults list is the only way a fault passes.** A fault not on the list fails the build. In the template check a listed fault that no longer fires also fails, so that list can only shrink, and it must be empty before a structure pull request is ready. The site check on real terrain has no known faults list at all: it must find zero faults, as ADR 0078 sets out. An exception is a tag in the template with a reason, written with `exempt` in the generator.

**The generators live in the repo.** `./gradlew :tools:structures:checkStructures` rebuilds every template and fails if one differs from what ships, and `./gradlew check` runs it. [ADR 0082](0082-build-tools-are-java-gradle-modules.md) moved the generators from Python to Java.

## Consequences

- A new block in a template with a shape other than a full cube needs a line in `BlockShapes`. The gametest fails until it has one.
- Gap jumps are not modelled. A sprint jump over a pit is a real route that the walker does not see, so a barrier check can pass where a skilled player gets across.
- A gap that fits a body only off centre, on neither a quarter nor a half block, reads as blocked. No shipped shape does this.
- The real site check loads only the chunks of the sites it audits. The server copies each site and three worker threads walk the copies. It is the slowest test in the suite.
- Placing a structure in the world joins panes, bars, fences and walls to their neighbours. The template check joins them the same way before it walks, so a row of panes is a wall there too.
- A site's terrain depends on the test world's seed, so a site found on one seed says nothing direct about another. The range of sites is what gives the confidence.
- Rooms are found by shape: a floor of at least three by three with three blocks of clearance, that no walk reaches. A small sealed void is not reported, and a large one is, until it is tagged.

## Update: the site audit is gone

The check on real sites took 26 of the 33 minutes in a gametest run, so it was removed along with its known faults list. The template check stays. Nothing now checks how a structure sits on real terrain, so `AuditOverworld` is left only for the hideout generation test, and the `GeneratorOptions` access widener is gone. The parts of this record about real sites and `VaultMobPaths` are history.

## Update: the known faults list is gone

The template list had to be empty before a structure pull request was ready, so it never held anything for long. It was removed, and now any template fault fails the build. A real exception is still a tag written with `exempt` in the generator.

## Update: a stale exemption is a fault

Templates carried about 7,900 exemptions that excused nothing. Most came from tagging every roof stair for every stair rule, and every Treasury rail for a rule that only fired on real sites. A tag like that can hide a real fault later. The audit now reports any exemption that no fault used as `STALE_EXEMPTION`, and the generator writes only the tags that fire. About 110 are left.

## Update: the site check is back

`SiteCheckGameTest` checks real sites again. It finds each site with the game's own placement and `createStructureStart`, so the search generates no chunks, then loads only the chunks of three sites at a time. It checks the world built the start the search planned, audits it, and fails if it audited fewer sites than it found. `AuditOverworld` is now `AuditWorld`, which builds the overworld and the Nether with the server's seed, and the `GeneratorOptions` access widener is back so the batch can turn structures on. It has no known faults list. ADR 0078 covers what it found and how sites are chosen.

In the world, the steps check starts from any ground a player can reach, because a jump across natural terrain on the way is not the structure's fault. A jump onto the structure itself still fails.
