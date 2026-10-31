package com.grahambartley.moredoors.config;

public record MoreDoorsConfig(
    MultiBlockConfig multiBlock,
    SlidingDoorConfig slidingDoors,
    LockConfig locks,
    KnockingConfig knocking,
    AdvancementConfig advancements,
    LootConfig loot) {

  public static final MoreDoorsConfig DEFAULT =
      new MoreDoorsConfig(
          MultiBlockConfig.DEFAULT,
          SlidingDoorConfig.DEFAULT,
          LockConfig.DEFAULT,
          KnockingConfig.DEFAULT,
          AdvancementConfig.DEFAULT,
          LootConfig.DEFAULT);

  public MoreDoorsConfig {
    multiBlock = multiBlock == null ? MultiBlockConfig.DEFAULT : multiBlock;
    slidingDoors = slidingDoors == null ? SlidingDoorConfig.DEFAULT : slidingDoors;
    locks = locks == null ? LockConfig.DEFAULT : locks;
    knocking = knocking == null ? KnockingConfig.DEFAULT : knocking;
    advancements = advancements == null ? AdvancementConfig.DEFAULT : advancements;
    loot = loot == null ? LootConfig.DEFAULT : loot;
  }

  public MoreDoorsConfig withMultiBlock(final MultiBlockConfig updated) {
    return new MoreDoorsConfig(updated, slidingDoors, locks, knocking, advancements, loot);
  }

  public MoreDoorsConfig withSlidingDoors(final SlidingDoorConfig updated) {
    return new MoreDoorsConfig(multiBlock, updated, locks, knocking, advancements, loot);
  }

  public MoreDoorsConfig withLocks(final LockConfig updated) {
    return new MoreDoorsConfig(multiBlock, slidingDoors, updated, knocking, advancements, loot);
  }

  public MoreDoorsConfig withKnocking(final KnockingConfig updated) {
    return new MoreDoorsConfig(multiBlock, slidingDoors, locks, updated, advancements, loot);
  }

  public MoreDoorsConfig withAdvancements(final AdvancementConfig updated) {
    return new MoreDoorsConfig(multiBlock, slidingDoors, locks, knocking, updated, loot);
  }

  public MoreDoorsConfig withLoot(final LootConfig updated) {
    return new MoreDoorsConfig(multiBlock, slidingDoors, locks, knocking, advancements, updated);
  }
}
