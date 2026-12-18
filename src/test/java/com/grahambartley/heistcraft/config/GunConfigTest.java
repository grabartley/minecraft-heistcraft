package com.grahambartley.heistcraft.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GunConfigTest {

  @Test
  @DisplayName("guns deal their full damage by default")
  void defaults() {
    assertEquals(100, GunConfig.DEFAULT.gunDamage());
  }

  @ParameterizedTest
  @CsvSource({"0,10", "9,10", "10,10", "250,250", "500,500", "501,500"})
  @DisplayName("gun damage is held between 10 and 500 percent")
  void gunDamageIsHeld(final int given, final int kept) {
    assertEquals(kept, GunConfig.DEFAULT.withGunDamage(given).gunDamage());
    assertEquals(kept, new GunConfig(given).gunDamage());
  }

  @ParameterizedTest
  @CsvSource({"100, 6.0, 6.0", "50, 6.0, 3.0", "10, 18.0, 1.8", "250, 2.5, 6.25", "500, 8.0, 40.0"})
  @DisplayName("gun damage scales a blow by its percentage")
  void scales(final int percent, final double blow, final double dealt) {
    assertEquals(dealt, new GunConfig(percent).scaled(blow), 1.0E-9);
  }
}
