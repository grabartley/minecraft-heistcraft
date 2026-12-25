# ADR 0107: Going down replaces a death

- **Status:** Accepted
- **Date:** 2026-12-23

## Context

COOP-1 says a player who would die inside a ward with a crewmate standing there is downed instead, after any totem. They crawl, can fire a one-handed gun and can do nothing else, until a crewmate revives them or their time runs out.

Carrying a body already empties a player's hands and keeps them off mounts. The shared `gore` module already makes a legless body crawl, and the shared `guns` module decides who may fire.

## Decision

**It is decided where vanilla asks for a totem.** `LivingEntity.damage` tries a totem only once a blow has taken the last health. Going down is the next answer to the same question, so a totem always goes first ([Last One Standing](0121-passive-skills-are-read-where-their-rule-lives.md) is asked before both), and armour, absorption and other mods' damage rules have already had their say. Damage that passes through invulnerability, such as `/kill` and the void, still kills.

**The server keeps the clock and the client reads the slowdown.** The time left and the attacker are a saved attachment, so a server crash does not get anyone up. Logging out while downed is a death. It is dealt as the server takes the player out of its list, because Fabric's disconnect event can run on the network thread, where nothing may touch the world. The place a vault holds for anyone who drops out is saved at the same moment, after that death, and only for a player who is still alive. The client does not need either to predict movement. What it needs is whether a player is down, and the 30% speed is an attribute modifier vanilla already sends to everyone who can see them. That modifier is the one sign both sides read. Vanilla pushes a swimmer along, up and down by fixed amounts that ignore the attribute, so the same 30% is applied to those pushes. It is applied to steering in the air too, and powder snow no longer lifts them.

**Crawling and gun handling are hooks in the shared library.** `GoreEvents.CRAWLS` lays a body down as a legless one lies, and `GunEvents.MAY_HANDLE` stops reloads and the like. HeistCraft answers both and owns the rules. The library also turns a lying player's arm to where they look, and starts their shots at the barrel.

**Hands are hidden, not emptied.** What the player holds stays in their inventory and reads as nothing, as it does when they carry a body. Both now go through `HiddenHands`.

**The arm with the gun has its own clip.** `downed_gun` moves only the arm that holds a one-handed gun, on a channel above the crawl. The legs and the other arm keep crawling while the gun points where the player looks.

**The first half second is safe.** A shotgun's pellets are separate hits in one tick, so without it one shell would put a player down and finish them.

**Bleeding out has its own damage type.** It names no attacker, so nothing reacts as if a new blow had landed. Whoever put the player down is set as their attacker first, and gets the kill and the death message. If they have gone by then, nobody does.

**A Nightborn vampire is never downed here.** Nightborn has its own downed state for vampires, with different rules, and it refuses an ordinary killing blow before the totem is asked. Only a blow that kills vampires for good gets past it, such as a stake or the sun, and that should kill. So the `heistcraft:never_downed` predicate names the players who die instead of going down. It matches the vampire faction Nightborn saves on the player, which is there from the moment they turn. A predicate is data, so neither mod's code refers to the other, and a data pack can change it. A player who turns while downed stops being downed within a second.

**A crewmate down under Nightborn's own rules cannot help.** They do not count as standing, cannot revive anyone, and show as downed in the crew list. The `heistcraft:helpless` predicate finds them the same way, from the downed state Nightborn saves. A vampire who is up again and escaping can help.

## Consequences

- Only a crewmate who is still standing in the ward can save anyone. The ward a player went down in is saved with their time left. When nobody in the crew stands in it any more, because they fell, left or logged out, everyone downed there dies in the same tick.
- After a server crash, a downed player who comes back before their crewmates dies.
- The clock runs during a revive, so a revive started in the last 3 seconds fails.
- A mod that kills by setting health instead of dealing damage kills outright.
- A mod that adds its own way to use an item, past Fabric's events and vanilla's packets, still has to ask whether the hand is empty.
