# ADR 0024: Abandoning an attempt is the failure that breaks a pick

- **Status:** Accepted
- **Date:** 2026-09-19
- **Amended by [ADR 0027](0027-the-lock-is-felt-rather-than-guessed.md):** a pick is no longer lost to a break chance. It wears as a tool, abandoning an attempt costs four points of its condition, and it snaps at zero. Abandonment is still the failure that costs a pick.

## Context

[ADR 0006](0006-lockpicking-timer-before-minigame.md) settled that lockpicking ships as a timed attempt first and the minigame second, both against the same server-side validation. [Issue #52](https://github.com/grabartley/minecraft-more-doors/issues/52) is stage one, and it asks for "pick breakage on failure, at a configurable chance".

A timed hold has no fail state. Left alone, it always succeeds: the timer runs out and the lock turns. So "failure" had to be given a meaning before a break chance could be rolled against anything, and the meaning chosen now is the one the minigame will inherit.

The second open question was where an attempt lives. An attempt spans many ticks, belongs to one player, and has to survive nothing: it must be gone when the player walks off, swaps items, has the door broken under them, or drops their connection.

## Abandoning the attempt is the failure

An attempt ends early for several reasons, and they are not all the player's doing. Only the ones that are roll the break chance:

| Ending | Cause | Rolled |
|---|---|---|
| The player strays more than two blocks | The player let go | Yes |
| The pick leaves their main hand | The player let go | Yes |
| The lock stops being the locked lock the attempt began against | Somebody else, or the world | No |
| Picking or the lock system is switched off | The operator | No |
| The player disconnects | Nobody | No |

The alternative was to roll on success, which reads as a tax on winning rather than a cost of failing, or to invent a fail state inside the timer, which is a coin flip dressed as a mechanic and makes the timer feel worse than it needs to. Tying breakage to abandonment means the player always knows why they lost the pick: they let go.

Charging for the other endings would break that. A player whose door is smashed by somebody else, or whose server operator switched picking off under them, did not make a decision, and a dropped connection is not one either. `PickInterruption` therefore reports *why* an attempt ended rather than merely that it did, and only an abandonment reaches the roll.

Disabling the cost entirely is one command away, and a server that wants picking to be free sets `pickBreakChance` to `0`. The default of `0.25` against a recipe that yields two picks makes an abandoned attempt sting without being a trip back to the crafting bench.

When the minigame lands it gains a real fail state of its own, and that becomes a second thing the same chance is rolled against. It does not displace this one: walking away mid-minigame is still abandoning the attempt.

## An attempt is server state keyed by player, not by door

`PickAttempts` holds one attempt per player in a single map, advanced once per server tick. A player can only pick one lock at a time, so the player is the natural key; keying by door would allow one player to start attempts on several doors and leave the interruption rules with nothing coherent to enforce.

Attempt state is deliberately **not** an attachment on the door. [ADR 0001](0001-position-keyed-attachment-store.md)'s store is persistent world state, and an attempt is neither: it must not survive a restart, and a half-finished pick saved into a world file is a bug rather than a feature. Every tick the registry reconciles itself against the connected player list, so a disconnect drops the attempt with no disconnect handler to forget to write.

The whole attempt is resolved on the server. The client sends the interaction that starts it and nothing else, which is the validation model ADR 0006 asked to settle before the minigame is built on top of it.

## Consequences

Interruption is now a single decision, `PickInterruption`, taking plain values rather than a world, so every rule it enforces is a unit test rather than a game test. The tier durations and the break chance validate the same way door size bounds do: a command that would make a harder metal quicker to pick than a softer one is rejected with the rule it broke, while a hand-edited file is reconciled on load rather than stopping the server booting ([ADR 0012](0012-door-size-bounds-are-always-enforced.md)).

The lock configuration is re-read every tick an attempt advances, so switching picking off takes effect on attempts already in flight rather than only on the next one.

Accepted drawback: a player whose game stutters at the wrong moment can stray far enough to lose an attempt, and a pick with it. The two-block allowance is generous enough that ordinary standing still never trips it, and the cost of being wrong is one of two picks from a nugget and a stick.
