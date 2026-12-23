# ADR 0108: The heist clock judges the run

- **Status:** Accepted
- **Date:** 2026-12-23
- **Superseded in part by [ADR 0109](0109-each-vault-has-its-own-pay.md):** a death no longer cancels the getaway payout.

## Context

[Issue #409](https://github.com/grabartley/minecraft-heistcraft/issues/409) builds the heist clock from the PRD glossary, with HEIST-17, HEIST-22, HEIST-30 and PLAN-8. Before this, a quiet run looked only at the heat when the prize was taken, the re-arm day moved each time somebody took a box, and a plan kept its own notes about alarms and covers. Payouts, records and the heist summary all need the same facts, so they need one place to read them.

## Decision

**`VaultRun` holds one clock for each player.** A `HeistClock` keeps the ticks counted, whether it has stopped, whether heat reached alarm or a cover was blown while it ran, and whether the player took the top prize. It is saved with the site and goes when the structure re-arms. Everything else asks the run.

**Time is counted while the player is online, wherever they are.** The PRD says leaving and coming back does not reset the clock, and only a disconnect pauses it. The count is taken once a second, and also at the exact tick a player joins, leaves the server or gets away. A crew member who is offline when the clock starts gets a paused one.

**Locks report that they were opened, and the vault listens.** The lock package may not know about vaults. It fires one event for a turned key, a finished pick, a keyhole switch and a broken lock. Vault doors, drills, boxes, twin keyholes and attacks on the Counting Order start the clock directly. A rule test lists every file that can start it, so a new one has to be added on purpose.

**A blast is traced to whoever set it off.** A lock broken by an explosion has no player attached. The explosion's own attacker is remembered while it runs, and is used as the breaker. A blast set off by another blast hands back to the first when it ends.

**An alarm counts against the clocks that are running when heat reaches it.** One that began before a clock started, or while its player was disconnected, does not, even if it is still ringing. The top prize still has to be taken at quiet heat.

**A quiet run can be lost after the prize.** HEIST-17 asks that heat never reached alarm while the clock ran, and the clock runs until the getaway. So an alarm on the way out shuts the bonus box and loses Smooth Criminal, which is earned at the getaway. Quiet As A Mouse is still earned at the prize, as its text says.

**Dying ends the visit at once, and is never a getaway.** The clock stops at the first visit the player leaves alive with the prize taken, in that visit or an earlier one. So a player who dies with the prize still has a clock running, and can go back in and leave alive to stop it. That getaway earns Smooth Criminal after a quiet run. It pays nothing, because a death still cancels the payout. The visit ends at the moment of death, not at the respawn, so a player who comes back to life outside is not taken for one who walked out.

**Letting yourself out does not start the clock.** Opening the vault door from outside does. From inside, the door opens for anyone, so a player who was locked in while casing can always leave.

**The first clock sets the re-arm day.** It is written once in a run and nothing moves it. A structure nobody started a heist in has no day and does not re-arm.

**When a hold ends, the player is walked out, not placed.** `Doorstep` starts at the main door and walks through doors, steps and ladders to the nearest place to stand under open sky. Picking the block in front of the door would fail for a Bank, whose door opens under a portico, and for the Mint, whose door opens into a tunnel. The main door is the one the structure's `siting` names. A structure that names none uses its entrance mark, which is by the door in all of them. The Deep Reserve's mark is at the foot of its lift, so it needs the named door. The Nether has no sky, so there a place counts as open with 16 blocks of air above it. If there is no way to walk out, the player comes back on top of whatever buries the doorway, and at the entrance mark where there is no named door or no sky. The player is moved when they next join, because an offline player cannot be.

**A held place never delays a re-arm.** While a hold lasts, heat stays as it was. Once the re-arm day comes, held places stop counting as somebody inside, so heat resets and the structure re-arms as if it were empty. That ends the hold. A place is held anywhere in the structure, not only in its ward, because the rooms around the ward are rebuilt too.

**A plan reads the clock.** Before the crew's clock starts, a visit is scouting and is forgotten when the player leaves. From then on the ways a member came in by are kept for the rest of the run.

**Old names still load.** `RenamedField` reads a saved field under its old name and writes the new one. A run saved before this change has no clocks, so its alarms are unknown and do not count against the player.

## Consequences

- An alarm outside a player's clock is invisible to a quiet run and to a plan. A crew that lets the alarm ring out while casing loses nothing.
- A player can stand far away and let the clock run. That costs them time and gains nothing.
- Setting off an explosive starts the clock only if it breaks a lock or hurts a Counting Order member. Its noise alone does not.
- A shot is heard before it hits. If a crew's first act is to shoot a guard, noise that takes heat to alarm came before the clock and does not count against them. A breaching charge raises its alarm after its blast, so it does count when the blast starts the clock.
- Creative and spectator players never start a clock.
- A hold that runs out does not cancel the prize. If the run is still going, the player can go back in and leave alive for their getaway. A re-arm does cancel it.
- A new way to open something in a vault must fire the lock event or start the clock itself.
