package com.grahambartley.heistcraft.vault.failsafe;

import com.grahambartley.heistcraft.vault.VaultType;
import java.util.EnumMap;
import java.util.Map;

public final class VaultFailsafes {

  private static final Map<VaultType, VaultFailsafe> BY_TYPE = new EnumMap<>(VaultType.class);

  private VaultFailsafes() {}

  public static void install(final VaultType type, final VaultFailsafe failsafe) {
    BY_TYPE.put(type, failsafe);
  }

  public static VaultFailsafe of(final VaultType type) {
    return BY_TYPE.getOrDefault(type, BellOnlyFailsafe.INSTANCE);
  }
}
