package com.grahambartley.heistcraft.config;

public final class ConfigFixtures {

  public static final HeistCraftConfig LOCKS_OFF =
      HeistCraftConfig.DEFAULT.withLocks(
          LockConfig.DEFAULT
              .withLocksEnabled(false)
              .withLockpickingEnabled(false)
              .withDropLockOnBreak(false));

  public static final HeistCraftConfig SLIDING_OFF =
      HeistCraftConfig.DEFAULT.withSlidingDoors(
          new SlidingDoorConfig(false, new AutomaticDoorConfig(false, 6)));

  private ConfigFixtures() {}
}
