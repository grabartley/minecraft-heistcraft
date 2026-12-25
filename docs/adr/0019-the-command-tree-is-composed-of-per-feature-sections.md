# ADR 0019: The command tree is composed of per-feature sections

- **Status:** Superseded by [ADR 0123](0123-settings-are-declared-once-on-the-shared-config-module.md)
- **Date:** 2026-09-13

## Context

[ADR 0010](0010-the-server-owns-config-clients-mirror-it.md) made the server the only writer of configuration and left open how an operator reaches that writer. The product requirement is absolute: every option this mod supports is settable from a command line, not most of them, and a headless server with no client mod is the case that has to work.

That surface is not small and it is not finished. Sizing alone carries four bounds and a splitting flag. Sliding, locks and knocking each bring their own values, and locks brings the largest set of all. A single class registering every node would pass review on the day sizing lands and fail the size limit long before locks does, and each feature epic would be editing the same file as the last one.

There is a second consumer coming. A configuration screen has to offer the same options with the same rules, and the requirement is that it shares the validation rather than restating it.

## Decision

**One root literal, and each feature contributes a section to it.**

A section is a small class that owns two things: the subtree of command nodes for its own options, and the lines that describe those options in status output. The root class composes the sections it is given and does nothing else. A feature epic adds a section and registers it; it never edits another feature's nodes.

Status is built from the sections rather than written separately. A section that adds an option and forgets to report it is the obvious failure mode of keeping a separate status formatter, so there is no separate status formatter.

**Rules live with the values, not with the commands.** The bounds record knows how to clamp itself and knows which rule an incoherent set of bounds breaks. The command asks it, so a hand-edited file and a typed command reach the same verdict from the same code. Per [ADR 0012](0012-door-size-bounds-are-always-enforced.md) they act on that verdict differently: the file is clamped, the command is refused with the rule it broke. That difference is a decision about who is watching, not a second set of rules.

**The permission gate is on the section, not on each leaf.** A section requiring operator permission hides its whole subtree from anybody else, so a non-operator does not merely fail to run a node, they cannot see it. Status carries no such requirement, because reading what a server is running is not a privileged act.

## Consequences

Adding a feature's options is additive. The root class does not grow, the size limit is not approached, and two epics touching configuration in parallel do not collide.

Status cannot drift from the option surface, because it is generated from the same sections that define it. The eventual configuration screen consumes sections the same way, so it inherits both the option list and the validation without restating either.

Accepted drawback: the tree is assembled at runtime from a list rather than written out as one readable literal chain. Reading the command surface means reading several small classes instead of one, and no single file shows the whole tree. That is the cost of the file staying small, and the status output doubles as the readable summary.

Accepted drawback: a section is free to name its options however it likes. Nothing forces `minDoorHeight` in the command tree to match `minDoorHeight` in the JSON file, and keeping them the same is a convention rather than a constraint. A test that pinned the two together would be pinning strings, which is worth less than it costs.

Accepted drawback: validation is complete rather than minimal. The bounds record names a violation for every rule it knows, including values below the physical floors, which the command tree already refuses at the argument itself and which a clamped record can never hold. Those reasons are therefore shipped with English text nobody can currently make appear. Trimming validation down to only what the command tree can reach would make the record's answer disagree with its own clamping, which is the property the two paths are built on, and would leave the configuration screen to rediscover the floors for itself.

Accepted drawback: gating a whole section means an operator-only section contributes status lines that any player can read. Values are not secret and the mod has no per-player configuration, so being able to read what a server runs while being unable to change it is the behaviour wanted, but it does mean the permission story is per-section for writes and open for reads rather than uniform.
