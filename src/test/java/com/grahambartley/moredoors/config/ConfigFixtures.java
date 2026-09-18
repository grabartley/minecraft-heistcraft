package com.grahambartley.moredoors.config;

public final class ConfigFixtures {

  public static final MoreDoorsConfig LOCKS_OFF =
      new MoreDoorsConfig(
          MultiBlockConfig.DEFAULT,
          SlidingDoorConfig.DEFAULT,
          new LockConfig(false, false, LockConfig.DEFAULT_KEYRING_CAPACITY, false),
          KnockingConfig.DEFAULT);

  public static final MoreDoorsConfig SLIDING_OFF =
      new MoreDoorsConfig(
          MultiBlockConfig.DEFAULT,
          new SlidingDoorConfig(false),
          LockConfig.DEFAULT,
          KnockingConfig.DEFAULT);

  private ConfigFixtures() {}
}
