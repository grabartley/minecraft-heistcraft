# ADR 0005: Unlocking and opening are separate steps

- **Status:** Accepted
- **Date:** 2026-08-22

## Context

The convenient behaviour for a locked door is that a player carrying the right key simply opens it. The key is checked silently, the door swings, and the lock is invisible to whoever is allowed through.

Convenient, and it destroys the feature. A lock nobody with a key ever notices provides no feedback that it exists, no way to tell a locked door from an unlocked one, and no way to deliberately leave a door unlocked for someone else.

## Decision

Lock state is tracked independently of door state, and the two are operated separately.

| Input | Condition | Result |
|---|---|---|
| Right-click | Unlocked | Door opens normally |
| Right-click | Locked | Lock rattle and feedback, **even holding the key** |
| Shift right-click | Matching key available | Toggles locked and unlocked |
| Shift right-click | No key, holding a lockpick | Lockpick attempt |

Holding a key never opens a door by itself.

## Consequences

Locking becomes a deliberate act with a deliberate reverse. A player can unlock their front door in the morning and leave it usable by everyone, which is impossible if the lock is silently bypassed for keyholders.

The rattle on a locked door gives immediate, unambiguous feedback, so a player never wonders whether a door is stuck, missing, or locked. That feedback fires for keyholders too, which is exactly what makes the lock state legible.

Splitting lock state from door state means a door can be locked while open, which is a coherent state and behaves sensibly rather than being an error to guard against.

The interaction model also leaves shift right-click free to mean "operate the lock" in all cases, so unlocking and lockpicking are the same gesture with different requirements, rather than two things to learn.

Accepted drawback: two interactions where one would do, on every locked door a player passes. This is a deliberate trade of convenience for legibility and control, and it matches how a real lock behaves.
