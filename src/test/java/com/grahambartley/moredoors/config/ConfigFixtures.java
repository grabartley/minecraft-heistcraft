package com.grahambartley.moredoors.config;

public final class ConfigFixtures {

  public static final MoreDoorsConfig LOCKS_OFF =
      new MoreDoorsConfig(
          MultiBlockConfig.DEFAULT,
          SlidingDoorConfig.DEFAULT,
          LockConfig.DEFAULT
              .withLocksEnabled(false)
              .withLockpickingEnabled(false)
              .withDropLockOnBreak(false),
          KnockingConfig.DEFAULT,
          AdvancementConfig.DEFAULT,
          LootConfig.DEFAULT);

  public static final MoreDoorsConfig SLIDING_OFF =
      new MoreDoorsConfig(
          MultiBlockConfig.DEFAULT,
          new SlidingDoorConfig(false, 20, new AutomaticDoorConfig(false, 6)),
          LockConfig.DEFAULT,
          KnockingConfig.DEFAULT,
          AdvancementConfig.DEFAULT,
          LootConfig.DEFAULT);

  private ConfigFixtures() {}
}
