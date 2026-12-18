package com.grahambartley.heistcraft.compat;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.gunsmith.Firearm;
import com.grahambartley.heistcraft.gunsmith.GunPart;
import com.grahambartley.heistcraft.gunsmith.Round;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

class GunsmithInfoTest {

  @ParameterizedTest
  @EnumSource(GunPart.class)
  @DisplayName("crafted parts point to the bench, rare parts say they cannot be crafted")
  void parts(final GunPart part) {
    assertEquals(
        List.of(part.crafted() ? GunsmithInfo.PART_KEY : GunsmithInfo.RARE_PART_KEY),
        GunsmithInfo.keysFor(part));
  }

  @ParameterizedTest
  @EnumSource(Firearm.class)
  @DisplayName("every gun page explains use, then how that gun is fed")
  void guns(final Firearm gun) {
    assertEquals(
        List.of(
            GunsmithInfo.GUN_KEY,
            gun.magazineId().isPresent()
                ? GunsmithInfo.MAGAZINE_FEED_KEY
                : GunsmithInfo.HAND_FEED_KEY),
        GunsmithInfo.keysFor(gun));
  }

  @ParameterizedTest
  @CsvSource({
    "PISTOL, heistcraft.info.round",
    "RIFLE, heistcraft.info.round",
    "SHELL, heistcraft.info.round",
    "SUBSONIC_PISTOL, heistcraft.info.round_variant",
    "ARMOUR_PIERCING_RIFLE, heistcraft.info.round_variant",
    "BREACHING_SHELL, heistcraft.info.round_variant"
  })
  @DisplayName("standard rounds and variants each get their own line")
  void rounds(final Round round, final String key) {
    assertEquals(List.of(key), GunsmithInfo.keysFor(round));
  }

  @ParameterizedTest
  @CsvSource({"SILVER_PISTOL", "SILVER_RIFLE", "SILVER_SHELL"})
  @DisplayName("silver rounds add the silver line")
  void silver(final Round round) {
    assertEquals(
        List.of(GunsmithInfo.VARIANT_KEY, GunsmithInfo.SILVER_KEY), GunsmithInfo.keysFor(round));
  }
}
