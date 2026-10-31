package com.grahambartley.moredoors.config;

public record MoreDoorsConfig(
    MultiBlockConfig multiBlock,
    SlidingDoorConfig slidingDoors,
    LockConfig locks,
    KnockingConfig knocking,
    AdvancementConfig advancements) {

  public static final MoreDoorsConfig DEFAULT =
      new MoreDoorsConfig(
          MultiBlockConfig.DEFAULT,
          SlidingDoorConfig.DEFAULT,
          LockConfig.DEFAULT,
          KnockingConfig.DEFAULT,
          AdvancementConfig.DEFAULT);

  public MoreDoorsConfig {
    multiBlock = multiBlock == null ? MultiBlockConfig.DEFAULT : multiBlock;
    slidingDoors = slidingDoors == null ? SlidingDoorConfig.DEFAULT : slidingDoors;
    locks = locks == null ? LockConfig.DEFAULT : locks;
    knocking = knocking == null ? KnockingConfig.DEFAULT : knocking;
    advancements = advancements == null ? AdvancementConfig.DEFAULT : advancements;
  }

  public MoreDoorsConfig withMultiBlock(final MultiBlockConfig updated) {
    return new MoreDoorsConfig(updated, slidingDoors, locks, knocking, advancements);
  }

  public MoreDoorsConfig withSlidingDoors(final SlidingDoorConfig updated) {
    return new MoreDoorsConfig(multiBlock, updated, locks, knocking, advancements);
  }

  public MoreDoorsConfig withLocks(final LockConfig updated) {
    return new MoreDoorsConfig(multiBlock, slidingDoors, updated, knocking, advancements);
  }

  public MoreDoorsConfig withKnocking(final KnockingConfig updated) {
    return new MoreDoorsConfig(multiBlock, slidingDoors, locks, updated, advancements);
  }

  public MoreDoorsConfig withAdvancements(final AdvancementConfig updated) {
    return new MoreDoorsConfig(multiBlock, slidingDoors, locks, knocking, updated);
  }
}
