# ADR 0030: Options are typed sections, and an edit is settled rather than replayed

- **Status:** Superseded by [ADR 0123](0123-settings-are-declared-once-on-the-shared-config-module.md)
- **Date:** 2026-09-29

## Context

[ADR 0019](0019-the-command-tree-is-composed-of-per-feature-sections.md) split the command tree into per-feature sections and promised that the configuration screen would consume the same sections, inheriting both the option list and the validation. When the screen arrived ([issue #59](https://github.com/grabartley/minecraft-heistcraft/issues/59)), each section still wrote its command nodes out by hand. The screen would have had to list the options a second time, and nothing would have caught a new option added to one list and not the other.

Not Enough Arrows had already solved this: a `config/option` package of typed option records, grouped into one `ConfigSection` per feature, which the command tree and the settings screen both walk. This family keeps its mods alike on purpose, so HeistCraft adopts that shape rather than inventing its own.

One thing does not carry over. Not Enough Arrows clamps a bad value. HeistCraft refuses it ([ADR 0012](0012-door-size-bounds-are-always-enforced.md)): a minimum above its maximum is rejected with the rule it broke. Refusing makes the order of changes matter. Raising both height bounds from 2 to 5 up to 6 to 8 is fine as a whole, but setting the minimum to 6 first breaks the rule against the old maximum of 5. An operator typing commands just types them in a working order. A screen saving several changes at once cannot ask the player to do that.

## Decision

**Every option is a typed record in a section, and the command tree and the screen are both built from the sections.** `SizeOptions` and `LockOptions` each give a `ConfigSection` of `BooleanOption` and `IntOption` records. A setting with a fixed list of values is a `ChoiceOption`, added for the metal settings in [ADR 0054](0054-a-built-in-lock-is-a-lock-that-travels-with-its-door.md). An option's id is its section followed by its command path, so `locks.pickDuration.gold` is the command `/heistcraft locks pickDuration gold`, and its translation keys come from the same id. Client state is a section too, `ClientOptions`, walked by the same screen code but never sent anywhere.

**An option proposes a change rather than writing one.** `propose` parses the typed text, checks the option's own range, and then asks the config record whether the result breaks a rule. The answer is accepted with the new config, or refused with the reason. The command node, the screen field, and the server's edit handler all call the same `propose`, so there is exactly one place each rule lives.

**A batch of changes is settled, not replayed in order.** `Settlement` keeps proposing whichever changes can be applied until a full pass makes no progress. If everything lands, the edit is accepted. If some change can never land, it is refused with that change's reason. The screen settles as you type, and the server settles again against its own current config when the edit arrives, using the same code.

**The screen sends the options it changed, not the whole config.** The server settles those changes onto whatever it holds now. Two operators changing different options at the same time both keep their changes, and anything the screen never touched stays as it is.

## Consequences

Adding an option means adding one record to one section, and it appears in the command tree, the screen, the edit handler, and the translation checks. The `/heistcraft status` lines were the exception here. [ADR 0052](0052-a-config-section-is-one-line-in-each-table.md) gives a plain section its status line from its options.

The command paths did not change, and every command gametest written before this record still passes. One argument did tighten: a pick duration below one tick is now refused by the argument itself, the way the size floors already were, rather than by the rule check after it.

Accepted drawback: settling repeats passes over the pending changes, so a batch of n changes can cost up to n proposals per pass and n passes. With fourteen options and each proposal building one small record, that is not measurable, but it is not free if the option list grows by orders of magnitude.

Accepted drawback: settling finds an order when one exists. It does not tell the player which order. If a change is refused, the reason names the rule it breaks against the values around it, which is the same answer a command gives.

Accepted drawback: the option id now doubles as the wire name of an edit. Renaming an option breaks a client and server on different versions, which the mod already requires to match.
