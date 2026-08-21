# ADR 0004: Access is proven by an item, not by ownership

- **Status:** Accepted
- **Date:** 2026-08-22

## Context

Locked doors need a rule for who may open them. The usual approach in multiplayer mods is an ownership model: the door records who placed it, plus a permission list of players allowed through.

Ownership models bring a permissions system with them, which brings trust lists, administration commands, transfer of ownership, and questions about what happens when a player leaves the server. They are also invisible: standing at a door tells you nothing about who can open it.

## Decision

There is no ownership and no permission system. A lock and its key share a UUID, and any key with a matching UUID operates that lock. Holding the item is the entire access check.

Keys are copied by crafting a key with a metal bar, preserving the UUID while changing only the cosmetic style. A key grants access from anywhere in the player's inventory, including inside a keyring, without needing to be held.

## Consequences

Access becomes a physical object that can be given, copied, hidden, lost, or stolen. That is far more interesting than a permission list, and it fits Minecraft, where almost everything of value is an item you carry.

It also removes an entire subsystem. There is no ownership to transfer, nothing to clean up when a player stops playing, and no administration surface to build or secure.

The access check must stay bounded. It searches loose inventory and keyrings only. Keys inside shulker boxes, ender chests, or other nested containers do not grant access, which keeps the check cheap on an interaction that happens constantly. Keyrings cannot contain keyrings for the same reason, since nesting would make the search recursive.

Accepted drawbacks: a stolen key is genuine access, with no way to revoke it short of replacing the lock, and a lost key locks out its owner. Both are consistent with how physical keys behave, and lockpicking exists as the escape hatch for everything except netherite.
