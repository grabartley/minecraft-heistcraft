package com.grahambartley.heistcraft.lock;

import com.grahambartley.heistcraft.config.BuiltInLockConfig;
import java.util.function.Function;

public enum BuiltInLockSlot {
  VAULT_DOOR(BuiltInLockConfig::vaultDoorMetal),
  NETHERITE_DOOR(BuiltInLockConfig::netheriteDoorMetal),
  VAULT_HATCH(BuiltInLockConfig::vaultHatchMetal);

  private final Function<BuiltInLockConfig, LockMetal> metal;

  BuiltInLockSlot(final Function<BuiltInLockConfig, LockMetal> metal) {
    this.metal = metal;
  }

  public LockMetal metalIn(final BuiltInLockConfig config) {
    return metal.apply(config);
  }
}
