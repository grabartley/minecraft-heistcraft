package com.grahambartley.moredoors.config;

public record MoreDoorsConfig(
    MultiBlockConfig multiBlock,
    SlidingDoorConfig slidingDoors,
    LockConfig locks,
    KnockingConfig knocking) {

  public static final MoreDoorsConfig DEFAULT =
      new MoreDoorsConfig(
          MultiBlockConfig.DEFAULT,
          SlidingDoorConfig.DEFAULT,
          LockConfig.DEFAULT,
          KnockingConfig.DEFAULT);

  public MoreDoorsConfig {
    multiBlock = multiBlock == null ? MultiBlockConfig.DEFAULT : multiBlock;
    slidingDoors = slidingDoors == null ? SlidingDoorConfig.DEFAULT : slidingDoors;
    locks = locks == null ? LockConfig.DEFAULT : locks;
    knocking = knocking == null ? KnockingConfig.DEFAULT : knocking;
  }

  public MoreDoorsConfig withMultiBlock(final MultiBlockConfig updated) {
    return new MoreDoorsConfig(updated, slidingDoors, locks, knocking);
  }

  public MoreDoorsConfig withSlidingDoors(final SlidingDoorConfig updated) {
    return new MoreDoorsConfig(multiBlock, updated, locks, knocking);
  }

  public MoreDoorsConfig withLocks(final LockConfig updated) {
    return new MoreDoorsConfig(multiBlock, slidingDoors, updated, knocking);
  }

  public MoreDoorsConfig withKnocking(final KnockingConfig updated) {
    return new MoreDoorsConfig(multiBlock, slidingDoors, locks, updated);
  }
}
