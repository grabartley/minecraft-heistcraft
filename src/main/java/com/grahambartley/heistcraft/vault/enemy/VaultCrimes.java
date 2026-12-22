package com.grahambartley.heistcraft.vault.enemy;

import com.grahambartley.heistcraft.vault.site.VaultFixture;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import net.minecraft.util.math.BlockPos;

public final class VaultCrimes {

  public static final int BARRACKS_REACH = 6;

  private VaultCrimes() {}

  public static boolean isStaffOnly(final VaultSite site, final BlockPos pos) {
    return site.warded(pos)
        || site.fixtures(VaultFixture.BARRACKS).stream()
            .anyMatch(barracks -> barracks.isWithinDistance(pos, BARRACKS_REACH));
  }
}
