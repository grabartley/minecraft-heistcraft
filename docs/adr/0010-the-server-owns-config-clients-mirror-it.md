# ADR 0010: The server owns configuration, clients mirror it

- **Status:** Accepted, amended by [ADR 0123](0123-settings-are-declared-once-on-the-shared-config-module.md), which moved the service, the bounds and the load to the shared config module
- **Date:** 2026-09-07

## Context

[ADR 0002](0002-doors-detect-their-opening.md) onwards describe behaviour that a server operator has to be able to turn off: door sizes, sliding doors, locks, lockpicking, knocking, doorbells. Those values are persisted per world, because a creative build server and a survival server on the same host want different answers.

The client needs the same values. A configuration screen has to show what the server is actually running rather than what the player's own file says, and rendering decisions such as whether a lock icon exists at all depend on whether locks are enabled on the server they joined.

That gives two copies of the same values, on two sides of a connection, one of which is a program the player can modify. The question a decision record has to answer is which copy is the truth and what happens to the other one.

## Decision

**The server's copy is the configuration. The client's copy is a mirror, and nothing decides anything from it.**

One service on the server owns the whole lifecycle: reading the world's file at server start, writing changes back, and announcing them. It is the only thing that writes configuration, so there is exactly one place where a value can change and exactly one place that has to be correct.

Every change fans out to every connected player rather than to the player who caused it. An operator flipping locks off is a fact about the server, not about their own session, and a player whose screen still shows locks as available is a player about to be told no by a server they can see disagreeing with them.

A joining player is sent the current values as part of joining, before they can interact with a door. The mirror is cleared when the connection drops, so the next server a player joins is never read through the last one's values. A client that has not heard from a server reads the shipped defaults, which is the correct answer for a client that is not on a server.

The mirror exists for display and prediction. Every rule that matters, whether a door opens, whether a lock applies, whether a size is allowed, is decided on the server against the server's copy, so a client that lies about its mirror gains nothing.

## Consequences

The client cannot drift. There is no merge, no negotiation, and no "who wrote last" question, because only one side ever writes. A configuration screen built on top of this is a view, and the write path it needs is a request to the server rather than a local edit.

Values are validated once. The configuration record clamps its own bounds, so a hand-edited file, a future command, and a future screen all land on the same clamped values without any of them repeating the rules.

Accepted drawback: there is a window between an operator changing a value and the packet arriving where a client's mirror is stale. It is one tick of network latency and it is only ever cosmetic, because nothing is enforced client-side, but a screen open at that moment will visibly correct itself.

Accepted drawback: every joining player costs one small packet, and every change costs one per connected player. On a busy server a rapid sequence of changes is a rapid sequence of broadcasts. The service does not broadcast when a change sets a value to what it already was, which removes the common case of a screen saving without editing anything, but it does not otherwise rate-limit.

Accepted drawback: configuration loads at server start rather than before the server is constructed. Nothing this mod does today needs a value earlier than that. A feature that does, in the way that biome modification does in Dogs Unleashed, will need the load moved earlier and this record superseded.
