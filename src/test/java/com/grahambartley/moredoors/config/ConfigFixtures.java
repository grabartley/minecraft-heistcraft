package com.grahambartley.moredoors.config;

public final class ConfigFixtures {

  public static final MoreDoorsConfig LOCKS_OFF =
      MoreDoorsConfig.DEFAULT.withLocks(
          LockConfig.DEFAULT
              .withLocksEnabled(false)
              .withLockpickingEnabled(false)
              .withDropLockOnBreak(false));

  public static final MoreDoorsConfig SLIDING_OFF =
      MoreDoorsConfig.DEFAULT.withSlidingDoors(
          new SlidingDoorConfig(false, 20, new AutomaticDoorConfig(false, 6)));

  private ConfigFixtures() {}
}
