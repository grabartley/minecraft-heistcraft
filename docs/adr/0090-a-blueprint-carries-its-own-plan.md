# ADR 0090: A Blueprint carries its own plan

- **Status:** Accepted
- **Date:** 2026-12-18

## Context

[Issue #300](https://github.com/grabartley/minecraft-heistcraft/issues/300) builds the Blueprint from the PRD (PLAN-1 to PLAN-6). A player cases rooms, marks guards through a spyglass, and reads it all back on a map screen. The Blueprint goes out of date when its vault re-arms.

A vault's site knew its bounds, wards and fixtures, but not its rooms, and nothing counted how many times it had re-armed. `VaultRun` already holds sixteen fields, the most one `RecordCodecBuilder` group can take.

## Decision

**The record lives on the item.** `BlueprintRecord` is a data component: the binding (site, type and run), the cased rooms with their marks, and the marked guards' routes. Handing a Blueprint to a crewmate hands over the plan, and a Plan Board (PLAN-7) can read it from the stack. Nothing about a plan is kept on the server.

**A room is a jigsaw piece.** `VaultAdoption` saves each piece of a vault as a `VaultRoom` on the site when it is adopted, named from its template path (`bank.hall`). The outer shell pieces are left out. Sites adopted before this change get their rooms on first use by `VaultRooms`, which reads the structure start from the start chunk only if that chunk is already loaded, and checks each site once.

**The site counts its runs.** `VaultSite.runs` goes up each time the vault re-arms. A Blueprint stores the run it was bound on, so "out of date" is a number compare. It sits on the site, not the run, because the run's codec is full.

**Casing is a sight check, not a crime.** A room is cased after 40 ticks in which the holder faces its middle within 45 degrees and a raycast reaches it from within 12 blocks. When the middle of the room is solid, the target moves to the nearest open cell within 4 blocks of it. The raycast passes through blocks in the `heistcraft:see_through` tag (glass, glass panes and iron bars), because vault windows are mostly panes and bars, and uses each other block's camera shape. Spyglass marking uses the same raycast. The 45 degree rule makes "look at the room" mean what it says. Casing never touches heat.

**Marks are server state shown as entity ids.** Each mark is kept per guard and per marker, so two crews can mark the same guard without wiping each other's mark. `GuardMarking` keeps marks in memory with an expiry, and every 5 ticks sends each player the ids of guards marked by anyone in their crew. The client outlines those ids through `MinecraftClient.hasOutline`. Marks end with the server, which is fine for a 60 second effect.

## Consequences

- Watcher eyes (COOP-6) and side entries (WAYS-3) are not on the plan yet, because neither exists. They join as new `RoomMarkKind` values when they are built.
- A room is as coarse as its jigsaw piece. A large piece reads as one room.
- Nightborn also forces outlines through `hasOutline`, at the head of the method. HeistCraft changes only the return value, so both work together. Each mod decides who to outline from its own state, and the hook is one line in each, so there is nothing to share in minecraft-shared.
- The map is drawn as a blueprint: a grid, frame and room outlines in light blue on blue paper, with white line icons and dashed white guard routes. The paper is a texture and the lines, level arrows and tooltips are drawn in code, so they stay one pixel wide at every map size.
