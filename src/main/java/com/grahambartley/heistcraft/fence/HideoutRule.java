package com.grahambartley.heistcraft.fence;

public final class HideoutRule {

  private static final int PERCENT = 100;
  private static final long X_MIX = 0x9E3779B97F4A7C15L;
  private static final long Z_MIX = 0xC2B2AE3D27D4EB4FL;
  private static final int SHIFT = 31;

  private HideoutRule() {}

  public static boolean enabled(final boolean vaultsEnabled, final boolean fenceEnabled) {
    return vaultsEnabled && fenceEnabled;
  }

  public static boolean rolls(final int chance, final int villageX, final int villageZ) {
    final long mixed = villageX * X_MIX ^ villageZ * Z_MIX;
    return Math.floorMod(mixed ^ mixed >>> SHIFT, PERCENT) < chance;
  }
}
