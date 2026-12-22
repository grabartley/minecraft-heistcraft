package com.grahambartley.heistcraft.vault.enemy;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.site.VaultFixture;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import java.util.List;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class VaultCrimesTest {

  private static final VaultSite SITE =
      VaultSite.fresh(
              new ChunkPos(0, 0),
              VaultTypes.BANK,
              new BlockBox(0, 0, 0, 60, 10, 60),
              List.of(new BlockBox(5, 1, 5, 10, 5, 10)),
              new BlockPos(0, 1, 0))
          .withFixture(VaultFixture.BARRACKS, new BlockPos(40, 1, 40));

  @Test
  @DisplayName("the ward and the ground by the barracks are for staff only")
  void staffOnly() {
    assertTrue(VaultCrimes.isStaffOnly(SITE, new BlockPos(7, 2, 7)));
    assertTrue(VaultCrimes.isStaffOnly(SITE, new BlockPos(43, 1, 40)));
  }

  @Test
  @DisplayName("the rest of the site is open to anyone")
  void open() {
    assertFalse(VaultCrimes.isStaffOnly(SITE, new BlockPos(20, 1, 20)));
  }
}
