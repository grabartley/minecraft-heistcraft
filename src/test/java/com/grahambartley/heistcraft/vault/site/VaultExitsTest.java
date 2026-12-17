package com.grahambartley.heistcraft.vault.site;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.vault.VaultTypes;
import java.util.List;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class VaultExitsTest {

  private static final BlockPos ENTRANCE = new BlockPos(100, 64, 100);
  private static final BlockPos DOOR = new BlockPos(10, 64, 10);
  private static final BlockBox WARD = new BlockBox(0, 60, 0, 20, 70, 20);
  private static final VaultSite SITE =
      VaultSite.fresh(
              new ChunkPos(0, 0),
              VaultTypes.MINT,
              new BlockBox(0, 0, 0, 200, 100, 200),
              List.of(WARD),
              ENTRANCE)
          .withFixture(VaultFixture.SEALED_DOOR, DOOR)
          .withFixture(VaultFixture.WAY_OUT, new BlockPos(50, 64, 50));

  @ParameterizedTest
  @CsvSource({
    "10,64,10,true",
    "12,64,8,true",
    "13,64,10,false",
    "10,68,10,true",
    "10,69,10,false",
    "10,63,10,true",
    "10,62,10,false",
    "50,64,52,true",
    "100,64,100,true",
    "30,64,30,false"
  })
  @DisplayName("cells beside a door, a marked way out, or the entrance are kept clear")
  void keptClear(final int x, final int y, final int z, final boolean expected) {
    assertEquals(expected, VaultExits.keptClear(SITE, new BlockPos(x, y, z)));
  }

  @Test
  @DisplayName("a ward's way out is the door nearest it")
  void nearestDoor() {
    final BlockPos far = new BlockPos(190, 64, 190);
    assertEquals(DOOR, VaultExits.wayOutOf(SITE.withFixture(VaultFixture.SEALED_DOOR, far), WARD));
  }

  @Test
  @DisplayName("with no door the way out is the entrance")
  void noDoor() {
    final VaultSite bare =
        VaultSite.fresh(new ChunkPos(0, 0), VaultTypes.MINT, WARD, List.of(WARD), ENTRANCE);
    assertEquals(ENTRANCE, VaultExits.wayOutOf(bare, WARD));
    assertTrue(VaultExits.keptClear(bare, ENTRANCE));
    assertFalse(VaultExits.keptClear(bare, DOOR));
  }
}
