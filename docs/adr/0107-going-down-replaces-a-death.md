# ADR 0107: Going down replaces a death

- **Status:** Accepted
- **Date:** 2026-12-23

## Context

COOP-1 says a player who would die inside a ward with a crewmate there is downed instead, after any totem. They crawl, can fire a one-handed gun and can do nothing else, until a crewmate revives them or their time runs out.

Carrying a body already empties a player's hands and keeps them off mounts. The shared `gore` module already makes a legless body crawl, and the shared `guns` module decides who may fire.

## Decision

**It is decided where vanilla asks for a totem.** `LivingEntity.damage` tries a totem only once a blow has taken the last health. Going down is the next answer to the same question, so a totem always goes first, and armour, absorption and other mods' damage rules have already had their say. Damage that passes through invulnerability, such as `/kill` and the void, still kills.

**The server keeps the clock and the client reads the slowdown.** The time left and the attacker are a saved attachment, so logging out does not help. The client does not need either to predict movement. What it needs is whether a player is down, and the 30% speed is an attribute modifier vanilla already sends to everyone who can see them. That modifier is the one sign both sides read. Vanilla pushes a swimmer along, up and down by fixed amounts that ignore the attribute, so the same 30% is applied to those pushes. It is applied to steering in the air too, and powder snow no longer lifts them.

**Crawling and gun handling are hooks in the shared library.** `GoreEvents.CRAWLS` lays a body down as a legless one lies, and `GunEvents.MAY_HANDLE` stops reloads and the like. HeistCraft answers both and owns the rules. The library also turns a lying player's arm to where they look, and starts their shots at the barrel.

**Hands are hidden, not emptied.** What the player holds stays in their inventory and reads as nothing, as it does when they carry a body. Both now go through `HiddenHands`.

**The arm with the gun has its own clip.** `downed_gun` moves only the arm that holds a one-handed gun, on a channel above the crawl. The legs and the other arm keep crawling while the gun points where the player looks.

**The first half second is safe.** A shotgun's pellets are separate hits in one tick, so without it one shell would put a player down and finish them.

**Bleeding out has its own damage type.** It names no attacker, so nothing reacts as if a new blow had landed. Whoever put the player down is set as their attacker first, and gets the kill and the death message. If they have gone by then, nobody does.

**Nightborn's vampires keep their own downed state.** Nightborn refuses a vampire's death before the totem is asked, unless the blow kills vampires for good. So an ordinary blow downs a vampire Nightborn's way, and a stake or a blow of that kind downs them HeistCraft's way. The two have different rules, so a vampire is never in both. Nightborn holds a downed vampire still with a speed modifier, `nightborn:downed_pinned`, and that is the sign HeistCraft reads. A vampire who has it and takes a blow that kills for good dies. A vampire who is down HeistCraft's way and then takes an ordinary killing blow is handed over to Nightborn's state. Bleeding out is in Nightborn's `kills_vampires` damage tag, or a vampire's time would run out and nothing would happen.

## Consequences

- A downed crewmate still counts as a crewmate inside, so a whole crew can be down at once. Each dies when their own time runs out.
- The clock runs during a revive, so a revive started in the last 3 seconds fails.
- A mod that kills by setting health instead of dealing damage kills outright.
- A mod that adds its own way to use an item, past Fabric's events and vanilla's packets, still has to ask whether the hand is empty.
