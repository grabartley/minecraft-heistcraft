# ADR 0012: Both size bounds are configurable and always enforced

- **Status:** Accepted
- **Date:** 2026-09-07

## Context

[ADR 0002](0002-doors-detect-their-opening.md) set the supported range at height 2 to 5 and width 1 to 5, and said both bounds are configurable. [ADR 0011](0011-an-opening-is-the-largest-rectangle-around-the-click.md) decided how an opening is resolved, and left one question open: what happens when nothing bounds the search, as on open ground under open sky, where every direction is walkable and no wall ever stops it.

That question is not really about open ground. It is about whether a maximum is a hint or a rule. If detection can return something larger than the configured maximum in any circumstance, then every consumer of it has to re-check, and the one that forgets ships the bug.

The minimum has the same problem from the other end. Until now the smallest supported door was a constant, so a server owner could raise the maximum but never require doors to be more than vanilla sized, and an opening too small to fill produced nothing with no way to say why.

## Decision

**Both bounds are configurable, and both are always enforced, horizontally and vertically.**

The maximum is enforced by construction rather than by a later check. Detection never looks further than the largest door the configuration allows, so it cannot return anything bigger, and there is no oversized case to handle downstream. Open ground is not a special case: it is an opening with no walls, so it yields the largest door the configuration allows, centred on the click, exactly as a cathedral archway does.

The minimum is a refusal rather than a clamp. An opening smaller than the configured minimum is not rounded up into the wall around it; it is refused, and the refusal carries a reason a player can be shown. Sizing up would mean placing a door through somebody's stonework.

A minimum configured above its maximum is reconciled downward, to the maximum, rather than rejected. A server starts with a workable pair of bounds and a door can still be placed. Reconciling upward would hand out doors larger than the operator asked for, and rejecting would stop a server booting over a typo, which the configuration standard rules out. The configuration is written back over the file it came from whenever the file does not already say exactly what was adopted, so the values on disk are always the values the server is running.

That applies to loading a file, which nobody is watching. A command is the opposite: somebody typed it and is waiting for an answer, so the command tree should refuse an invalid pair outright and say why, rather than silently accepting one thing and doing another. Clamp what arrives from a file, reject what arrives from a person.

Both paths answer to the same numbers. The supported range lives on the configuration record as constants, and the command tree checks against those rather than restating them, so there is one place a bound changes and the record stays the only thing that can silently adjust a value.

## Consequences

There is exactly one place a size can be decided, and it cannot produce an out-of-range answer, so the placement and double-door work downstream inherits the guarantee instead of re-checking it. A change to either bound takes effect on the next click, with no restart, because the bounds are read per detection rather than captured when anything is constructed.

Refusals explain themselves. Every reason carries a translation key with shipped English text, so the eventual player-facing message is a lookup rather than a new decision, and a reason added later without text fails the build.

Accepted drawback: a click on open ground gives a five by five door where vanilla gives a single one. That follows from the rule and is the intended answer, since there genuinely is that much room, but it will surprise a player who expected a doorway-shaped mod to only work in doorways. Whether placement should additionally require something wall-like around the opening is a separate question, and belongs to the issue that owns placement.

Accepted drawback: reconciling a bad pair of bounds downward is quiet. A server owner who sets a minimum above their maximum gets working doors at the maximum rather than an error; the file is corrected under them and a line is logged, but nothing refuses to start. That is the right trade for an owner who is not watching the console, and it is why the command path is specified to reject instead.

Accepted drawback: the write-back is a normalisation, not a surgical correction. The file is compared as text, so an owner's indentation, key order, and any comments their editor allowed are replaced by the canonical form on the first start after anything changes, including an upgrade that adds a setting. The alternative, tracking which individual values were adjusted, buys tidier diffs for a file that is meant to be edited through commands anyway.

Accepted drawback: reconciliation is destructive to intent. Lowering a maximum drags an equal minimum down with it, and raising the maximum again does not restore the minimum the owner originally set. Keeping the unreachable value would mean the file no longer describes what the server does, which is the property this record is built on.
