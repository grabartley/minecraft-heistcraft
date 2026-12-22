package com.grahambartley.heistcraft.gore;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.gunsmith.Firearm;
import com.grahambartley.heistcraft.gunsmith.Round;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

class GunWoundTest {

  @ParameterizedTest
  @CsvSource({
    "PUMP_SHOTGUN, SHELL, 0.0, 8, 0.2",
    "PUMP_SHOTGUN, SHELL, 5.0, 5, 0.2",
    "PUMP_SHOTGUN, SILVER_SHELL, 3.0, 8, 0.2",
    "PUMP_SHOTGUN, RUBBER_SHELL, 3.0, 8, 0.2",
    "PUMP_SHOTGUN, SHELL, 5.01, 8, 0.0",
    "PUMP_SHOTGUN, SHELL, 2.0, 4, 0.0",
    "PUMP_SHOTGUN, BREACHING_SHELL, 2.0, 1, 0.0",
    "MARKSMAN_RIFLE, RIFLE, 60.0, 1, 0.2",
    "MARKSMAN_RIFLE, HOLLOW_POINT_RIFLE, 60.0, 1, 0.4",
    "CARBINE, HOLLOW_POINT_RIFLE, 30.0, 1, 0.4",
    "SERVICE_PISTOL, HOLLOW_POINT_PISTOL, 1.0, 1, 0.4",
    "SERVICE_PISTOL, PISTOL, 1.0, 1, 0.0",
    "POCKET_PISTOL, PISTOL, 1.0, 1, 0.0",
    "REVOLVER, SILVER_PISTOL, 1.0, 1, 0.0",
    "SUBMACHINE_GUN, SUBSONIC_PISTOL, 1.0, 1, 0.0",
    "CARBINE, ARMOUR_PIERCING_RIFLE, 1.0, 1, 0.0"
  })
  @DisplayName("the chance of a lost limb follows the gun, the round, the distance and the pellets")
  void limbChance(
      final Firearm gun,
      final Round round,
      final double distance,
      final int pellets,
      final double chance) {
    assertEquals(chance, GunWound.of(gun, round, distance, pellets, 1.0).limbChance());
  }

  @ParameterizedTest
  @CsvSource({"1.0, 0.2", "0.0, 0.0", "0.5, 0.1", "2.0, 0.4"})
  @DisplayName("a round's own limb chance multiplies the chance of a lost limb")
  void limbMultiplier(final double multiplier, final double chance) {
    assertEquals(
        chance, GunWound.of(Firearm.MARKSMAN_RIFLE, Round.RIFLE, 1.0, 1, multiplier).limbChance());
  }

  @ParameterizedTest
  @CsvSource({"HOLLOW_POINT_PISTOL, 0.4", "PISTOL, 0.0", ", 0.0"})
  @DisplayName("a gun from another mod takes limbs only with a hollow point")
  void anotherModsGun(final Round round, final double chance) {
    assertEquals(new GunWound(chance, 0.0, false), GunWound.of(null, round, 1.0, 8, 1.0));
  }

  @ParameterizedTest
  @EnumSource(Firearm.class)
  @DisplayName("only the marksman rifle can take a head, half the time")
  void headChance(final Firearm gun) {
    assertEquals(
        gun == Firearm.MARKSMAN_RIFLE ? 0.5 : 0.0,
        GunWound.of(gun, null, 1.0, 8, 1.0).headChance());
  }

  @ParameterizedTest
  @CsvSource({
    "PUMP_SHOTGUN, 2, true",
    "PUMP_SHOTGUN, 8, true",
    "PUMP_SHOTGUN, 1, false",
    "MARKSMAN_RIFLE, 1, false"
  })
  @DisplayName("blood scatters when more than one pellet of a shotgun lands")
  void scattered(final Firearm gun, final int pellets, final boolean scattered) {
    assertEquals(scattered, GunWound.of(gun, null, 20.0, pellets, 1.0).scattered());
  }
}
