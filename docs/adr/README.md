# Architecture Decision Records

These records capture **why** HeistCraft is built the way it is. They are not specifications: what the mod does lives in [`../prd.md`](../prd.md), and the acceptance criteria for a specific piece of work live on the issue that owns it.

A record is historical. When a decision changes, add a new record superseding the old one rather than editing it, so the reasoning behind the original choice is not lost.

The engineering standards for every mod in this family are the [shared mod standards](https://github.com/grabartley/grabartley-plugins/blob/main/plugins/minecraft-modding/standards.md).

| Record | Decision |
|---|---|
| [0001](0001-position-keyed-attachment-store.md) | Behaviour attaches to vanilla doors through a position-keyed store |
| [0002](0002-doors-detect-their-opening.md) | Doors detect their opening instead of shipping an item per size |
| [0003](0003-wide-doors-split-by-default.md) | Wide doors split into double doors by default |
| [0004](0004-access-by-item-not-ownership.md) | Access is proven by an item, not by ownership |
| [0005](0005-unlocking-and-opening-are-separate.md) | Unlocking and opening are separate steps |
| [0006](0006-lockpicking-timer-before-minigame.md) | Lockpicking ships as a timer before the minigame |
| [0007](0007-one-interaction-pipeline-for-doors.md) | Every door interaction resolves through one pipeline |
| [0008](0008-one-registration-site-per-door-style.md) | A door style is one entry in one list |
| [0009](0009-attachments-leave-with-their-door.md) | An attachment leaves when its door leaves |
| [0010](0010-the-server-owns-config-clients-mirror-it.md) | The server owns configuration, clients mirror it |
| [0011](0011-an-opening-is-the-largest-rectangle-around-the-click.md) | An opening is the largest rectangle around the click |
| [0012](0012-door-size-bounds-are-always-enforced.md) | Both size bounds are configurable and always enforced |
| [0013](0013-a-linter-forbids-comments-rather-than-a-formatter-stripping-them.md) | A linter forbids comments rather than a formatter stripping them |
| [0014](0014-textures-are-authored-as-palette-mapped-text.md) | Textures are authored as palette-mapped text |
| [0015](0015-one-gate-holds-every-texture-to-its-source.md) | One gate holds every texture to its source |
| [0016](0016-a-doors-vertical-extent-is-a-segment-not-a-half.md) | A door's vertical extent is a segment, not a half |
| [0017](0017-a-multi-block-door-is-one-record-with-a-controller.md) | A multi-block door is one record addressed by a controller |
| [0018](0018-a-leaf-is-one-door-and-it-swings-by-moving.md) | A leaf is one door, and it swings by moving |
| [0019](0019-the-command-tree-is-composed-of-per-feature-sections.md) | The command tree is composed of per-feature sections |
| [0020](0020-the-mod-declares-only-the-dependencies-it-uses.md) | The mod declares only the dependencies it uses |
| [0021](0021-a-saloon-door-is-a-short-leaf-that-swings-both-ways-and-comes-back.md) | A saloon door is a short leaf that swings both ways and comes back |
| [0022](0022-a-texture-is-a-png-and-nothing-else.md) | A texture is a PNG and nothing else |
| [0023](0023-a-lock-anchors-to-one-cell-and-refusals-run-through-one-gate.md) | A lock anchors to one cell, and every refusal runs through one gate |
| [0024](0024-abandoning-an-attempt-is-the-failure-that-breaks-a-pick.md) | Abandoning an attempt is the failure that breaks a pick |
| [0025](0025-the-picking-pose-is-keyframe-data-on-the-vanilla-model.md) | The picking pose is keyframe data on the vanilla player model |
| [0026](0026-the-server-decides-picking-and-the-client-only-draws-it.md) | The server decides picking, and the client only draws it |
| [0027](0027-the-lock-is-felt-rather-than-guessed.md) | The lock is felt rather than guessed |
| [0028](0028-a-lock-is-a-row-of-pins-that-bind-in-turn.md) | A lock is a row of pins that bind in turn |
| [0029](0029-the-client-withholds-its-prediction-at-a-locked-door.md) | The client withholds its prediction at a locked door |
| [0030](0030-options-are-typed-sections-and-an-edit-is-settled.md) | Options are typed sections, and an edit is settled rather than replayed |
| [0031](0031-a-knock-is-the-first-hit-of-an-empty-hand.md) | A knock is the first hit of an empty hand |
| [0032](0032-every-sound-goes-through-one-player-that-decides-who-hears-it.md) | Every sound goes through one player that decides who hears it |
| [0033](0033-a-doorbell-gives-no-redstone-signal.md) | A doorbell gives no redstone signal |
| [0034](0034-a-sliding-door-is-drawn-by-one-block-entity-and-felt-in-quarters.md) | A sliding door is drawn by one block entity and felt in quarters |
| [0035](0035-a-rising-door-is-cut-off-at-the-top-of-its-doorway.md) | A rising door is cut off at the top of its doorway |
| [0036](0036-a-silent-door-is-named-by-a-tag-and-quiet-on-every-path.md) | A silent door is named by a tag and is quiet on every path |
| [0037](0037-a-dyed-door-keeps-its-colour-in-a-block-entity.md) | A dyed door keeps its colour in a block entity |
| [0038](0038-a-dutch-door-opens-its-rows-on-their-own.md) | A Dutch door opens its rows on their own |
| [0039](0039-a-pet-door-lets-pets-through-by-collision.md) | A pet door lets pets through by collision, not by opening |
| [0040](0040-a-style-may-draw-vanilla-textures-by-reference.md) | A style may draw vanilla textures by reference |
| [0041](0041-a-lock-claims-the-click-before-any-door-sees-it.md) | A lock claims the click before any door sees it |
| [0042](0042-unit-tests-need-set-registry-key-widened.md) | Unit tests need `setRegistryKey` widened |
| [0043](0043-a-parting-door-is-cut-at-the-sides-of-its-doorway.md) | A parting door is cut at the sides of its doorway |
| [0044](0044-a-heavy-door-is-one-leaf-drawn-turning-about-its-hinge.md) | A heavy door is one leaf drawn turning about its hinge |
| [0045](0045-unit-tests-let-go-of-the-blocks-and-items-they-build.md) | Unit tests let go of the blocks and items they build |
| [0046](0046-recipe-viewers-show-special-crafting-as-worked-examples.md) | Recipe viewers show special crafting as worked examples |
| [0047](0047-a-door-is-modelled-in-blockbench-and-sliced-into-cells.md) | A door is modelled in Blockbench and sliced into cells |
| [0048](0048-a-lock-is-picked-by-finding-one-sweet-spot.md) | A lock is picked by finding one sweet spot |
| [0049](0049-a-tamed-pet-is-any-owned-tameable.md) | A tamed pet is any owned tameable |
| [0050](0050-advancement-experience-is-paid-by-a-listener.md) | Advancement experience is paid by a listener, and one criterion carries the simple milestones |
| [0051](0051-world-loot-reads-its-settings-at-roll-time.md) | World loot reads its settings when a chest rolls |
| [0052](0052-a-config-section-is-one-line-in-each-table.md) | A config section is one line in each table |
| [0053](0053-a-trapdoor-takes-a-lock-the-way-a-door-does.md) | A trapdoor takes a lock the way a door does |
| [0054](0054-a-built-in-lock-is-a-lock-that-travels-with-its-door.md) | A built-in lock is a lock that travels with its door |
| [0055](0055-the-advancement-tab-draws-one-painting.md) | The advancement tab draws one painting |
| [0056](0056-a-gate-lever-holds-its-link-and-the-world-holds-the-way-back.md) | A Gate Lever holds its link, and the world holds the way back |
| [0057](0057-a-keyhole-switch-is-one-block-per-metal-that-picking-can-target.md) | A keyhole switch is one block per metal that picking can target |
| [0058](0058-a-failed-pick-is-an-event-and-the-alarm-only-listens.md) | A failed pick is an event, and the alarm only listens |
| [0059](0059-a-locksmith-trades-through-vanilla-with-small-steps-around-it.md) | A locksmith trades through vanilla, with small steps around it |
| [0060](0060-a-village-shop-is-always-in-the-pool-and-the-generator-decides.md) | A village shop is always in the pool, and the generator decides |
| [0061](0061-a-camouflage-door-is-an-opaque-block-that-draws-another-blocks-model.md) | A camouflage door is an opaque block that draws another block's model |
| [0062](0062-a-hatch-shares-the-door-core-and-is-not-a-door.md) | A hatch shares the door core and is not a door |
| [0063](0063-vanilla-materials-draw-vanilla-textures.md) | Vanilla materials draw vanilla textures |
| [0065](0065-vault-rarity-is-read-by-the-placement-as-chunks-generate.md) | Vault rarity is read by the placement as chunks generate |
| [0066](0066-enemies-out-of-reach-stand-down-by-generation.md) | Enemies out of reach stand down by generation |
| [0067](0067-a-vault-restores-itself-a-chunk-at-a-time.md) | A vault restores itself a chunk at a time |
| [0068](0068-a-vault-that-reaches-an-older-chunk-is-retired.md) | A vault that reaches an older chunk is retired |
| [0069](0069-noise-is-a-site-event-and-a-sensor-only-hears-players.md) | Noise is a site event and a sensor only hears players |
| [0070](0070-counting-order-models-are-plain-exported-entity-models.md) | Counting Order models are plain exported entity models |
| [0071](0071-a-survey-checks-layouts-away-from-the-main-thread.md) | A survey checks layouts away from the main thread |
| [0072](0072-a-picks-terms-come-from-the-gap-to-the-lock.md) | A pick's terms come from the gap between its rating and the lock, and strain stays for the attempt |
| [0079](0079-a-crime-needs-a-witness-and-a-full-bar-breaks-the-pick.md) | A crime needs a witness, and a full bar breaks the pick |
| [0080](0080-a-held-key-turns-the-lock-and-a-vault-locks-its-own-boxes.md) | A held key turns the lock, and a vault locks its own boxes |
| [0081](0081-every-door-plays-a-blockbench-clip.md) | Every door plays a Blockbench clip |
| [0082](0082-build-tools-are-java-gradle-modules.md) | Build tools are Java Gradle modules |
| [0083](0083-unit-tests-run-inside-fabrics-class-loader.md) | Unit tests run inside Fabric's class loader |
| [0084](0084-enemies-and-moving-props-are-geckolib-models.md) | Enemies and moving props are GeckoLib models |
| [0085](0085-a-door-leaf-is-composed-whole-from-a-recipe.md) | A door leaf is composed whole from a recipe |
| [0086](0086-a-vault-type-is-data.md) | A vault type is data |
| [0087](0087-crews-are-a-server-roster-and-roles-belong-to-a-plan.md) | Crews are a server roster and roles belong to a plan |
| [0088](0088-heist-gear-ships-before-the-systems-it-feeds.md) | Heist gear ships before the systems it feeds |
| [0089](0089-a-disguise-is-a-per-player-cover-kept-beside-the-run.md) | A disguise is a per player cover kept beside the run |
| [0090](0090-a-blueprint-carries-its-own-plan.md) | A Blueprint carries its own plan |
| [0091](0091-world-features-never-write-into-a-vault.md) | World features never write into a vault |
| [0092](0092-guns-are-shared-library-data-made-in-batches-at-the-bench.md) | Guns are shared library data, made in batches at the bench |
| [0093](0093-stuns-and-smoke-stop-mobs-at-sight-and-thinking.md) | Stuns and smoke stop mobs at sight and thinking |
| [0094](0094-wielded-items-are-3d-models-of-vanilla-textures-and-arms-tiles.md) | Wielded items are 3D models of vanilla textures and arms tiles |
| [0095](0095-vault-interiors-roll-from-room-sockets.md) | Vault interiors roll from room sockets |
| [0096](0096-per-watcher-awareness-replaces-instant-sight.md) | Per-watcher awareness replaces instant sight |
| [0097](0097-wanted-levels-are-a-record-per-player-fed-by-witnesses.md) | Wanted levels are a record per player, fed by witnesses |
| [0098](0098-lost-parts-roll-on-the-shared-gore-module.md) | Lost parts roll by HeistCraft's own chances on the shared gore module |
| [0099](0099-heist-props-are-plain-models-in-parts.md) | Heist props are plain models in parts |
| [0100](0100-a-body-is-the-guard-himself.md) | A body is the guard himself, not a new entity |
| [0101](0101-a-plan-is-judged-from-visits.md) | A plan is judged from each member's visit |
| [0102](0102-silent-weapons-are-silenced-at-the-entity.md) | Silent weapons are silenced at the entity |
| [0103](0103-gadget-guns-launch-their-own-projectiles.md) | Gadget guns launch their own projectiles |
| [0104](0104-the-gunsmiths-bench-is-one-shapeless-grid.md) | The Gunsmith's Bench is one shapeless grid |
| [0105](0105-shares-and-re-arms-belong-to-the-run.md) | Crew shares and re-arms belong to the run |
| [0106](0106-heavy-loot-is-a-rule-of-the-vault.md) | Heavy loot is a rule of the vault, not of the item |
| [0107](0107-going-down-replaces-a-death.md) | Going down replaces a death |
| [0108](0108-the-heist-clock-judges-the-run.md) | The heist clock judges the run |
| [0109](0109-each-vault-has-its-own-pay.md) | Each vault has its own pay |
| [0110](0110-a-getaway-makes-one-result.md) | A getaway makes one result |
| [0111](0111-skills-are-paid-by-the-run.md) | Skills are paid by the run |
| [0112](0112-uniques-belong-to-the-vault-and-the-prize-to-the-player.md) | Uniques belong to the vault, and the prize to the player |
| [0113](0113-a-pocket-is-settled-by-the-run.md) | A pocket is settled by the run |
| [0114](0114-staff-rooms-are-read-from-the-template.md) | Staff rooms are read from the template |
| [0115](0115-gunfire-is-heard-by-what-is-in-range.md) | Gunfire is heard by what is in range |
| [0116](0116-the-server-times-a-glass-cut.md) | The server times a glass cut |
| [0117](0117-the-grappling-hook-rides-on-the-shared-grapple.md) | The grappling hook rides on the shared grapple |
| [0118](0118-only-the-counting-order-minds-a-robbery.md) | Only the Counting Order minds a robbery, and it knows a wanted face |
| [0119](0119-a-village-holds-its-own-grudge.md) | A village holds its own grudge |
| [0120](0120-a-fitted-mod-is-a-part-placed-by-data.md) | A fitted mod is a part placed by data |
| [0121](0121-passive-skills-are-read-where-their-rule-lives.md) | Passive skills are read where their rule lives |
| [0122](0122-tests-settle-nearby-chunks-before-placing-a-structure.md) | Tests settle nearby chunks before placing a structure |
| [0123](0123-settings-are-declared-once-on-the-shared-config-module.md) | Settings are declared once on the shared config module |
| [0124](0124-shift-changes-follow-the-clock-and-rain-shortens-the-gun-stat.md) | Shift changes follow the clock, and rain shortens the gun stat |
| [0125](0125-ammo-is-data-and-the-breaching-shell-acts-on-the-block-it-hits.md) | Ammo is data, and the breaching shell acts on the block it hits |

## Writing A New Record

Cover the context, the decision, and the consequences, including the drawbacks accepted. A record that lists only benefits is not a decision record, it is an advertisement.

Record reasoning that is not obvious from reading the code. If the next person would arrive at the same choice anyway, it does not need a record.
