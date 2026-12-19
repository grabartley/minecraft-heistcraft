package com.grahambartley.heistcraft.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GunConfigTest {

  @Test
  @DisplayName("guns deal their full damage and explosives break blocks only outside a ward")
  void defaults() {
    assertEquals(100, GunConfig.DEFAULT.gunDamage());
    assertTrue(GunConfig.DEFAULT.explosivesBreakBlocks());
    assertFalse(GunConfig.DEFAULT.explosivesBreakBlocksInWard());
  }

  @ParameterizedTest
  @CsvSource({"0,10", "9,10", "10,10", "250,250", "500,500", "501,500"})
  @DisplayName("gun damage is held between 10 and 500 percent")
  void gunDamageIsHeld(final int given, final int kept) {
    assertEquals(kept, GunConfig.DEFAULT.withGunDamage(given).gunDamage());
    assertEquals(kept, new GunConfig(given, true, false).gunDamage());
  }

  @ParameterizedTest
  @CsvSource({"100, 6.0, 6.0", "50, 6.0, 3.0", "10, 18.0, 1.8", "250, 2.5, 6.25", "500, 8.0, 40.0"})
  @DisplayName("gun damage scales a blow by its percentage")
  void scales(final int percent, final double blow, final double dealt) {
    assertEquals(dealt, GunConfig.DEFAULT.withGunDamage(percent).scaled(blow), 1.0E-9);
  }

  @ParameterizedTest
  @CsvSource({
    "true, false, false, true",
    "true, false, true, false",
    "false, true, false, false",
    "false, true, true, true",
    "true, true, true, true",
    "false, false, false, false"
  })
  @DisplayName("each setting decides breaking on its own side of a ward")
  void breakingFollowsTheWard(
      final boolean outside, final boolean inside, final boolean warded, final boolean breaks) {
    final GunConfig config =
        GunConfig.DEFAULT
            .withExplosivesBreakBlocks(outside)
            .withExplosivesBreakBlocksInWard(inside);

    assertEquals(breaks, config.explosivesBreak(warded));
  }

  @Test
  @DisplayName("each wither changes only its own field")
  void withersKeepTheOtherFields() {
    final GunConfig custom = new GunConfig(250, false, true);

    assertEquals(new GunConfig(300, false, true), custom.withGunDamage(300));
    assertEquals(new GunConfig(250, true, true), custom.withExplosivesBreakBlocks(true));
    assertEquals(new GunConfig(250, false, false), custom.withExplosivesBreakBlocksInWard(false));
  }
}
