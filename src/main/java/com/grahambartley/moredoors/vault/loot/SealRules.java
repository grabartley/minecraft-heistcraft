package com.grahambartley.moredoors.vault.loot;

import com.grahambartley.moredoors.vault.VaultType;

public final class SealRules {

  private SealRules() {}

  public static boolean due(final VaultType type, final boolean deepReserveEnabled) {
    return type == VaultType.DEEP_RESERVE || (type == VaultType.BANK && !deepReserveEnabled);
  }
}
