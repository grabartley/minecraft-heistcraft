# ADR 0049: A tamed pet is any owned tameable

- **Status:** Accepted
- **Date:** 2026-10-31
- **Supersedes in part [ADR 0039](0039-a-pet-door-lets-pets-through-by-collision.md):** the check on who counts as tamed.

## Context

ADR 0039 let an entity through a pet door only if it was a `TameableEntity` reporting itself tamed. COMPAT-11 says entities from other mods are treated by what they are. A tamed pet from another mod that implements vanilla's `Tameable` interface without extending `TameableEntity` counted as untamed. [Issue #156](https://github.com/grabartley/minecraft-heistcraft/issues/156) asked for the docs and the behaviour to agree.

## Decision

**`PetPassage.isTamedPet` accepts a `TameableEntity` that reports itself tamed, and any other `Tameable` that has an owner.** `TameableEntity` keeps its own check, because a wolf can be tamed with no owner. The flap's settle check looks at every entity in the cell rather than only `TameableEntity`, so it agrees with that rule.

## Consequences

Tamed pets from other mods pass whichever base class they use. The size limit still applies.

Vanilla animals that use `Tameable` without being `TameableEntity` now pass if they are owned and small enough, such as a tamed foal, donkey foal, llama cria or baby camel. Adults are too big. That fits the rule that small tamed pets use the flap, so it is accepted.
