package com.grahambartley.heistcraft.vault.heat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.gunsmith.Firearm;
import com.grahambartley.shared.guns.api.Hands;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ShotNoiseTest {

  @ParameterizedTest
  @CsvSource({
    "SERVICE_PISTOL,PISTOL_SHOT",
    "POCKET_PISTOL,PISTOL_SHOT",
    "REVOLVER,PISTOL_SHOT",
    "SUBMACHINE_GUN,PISTOL_SHOT",
    "PUMP_SHOTGUN,HEAVY_SHOT",
    "CARBINE,HEAVY_SHOT",
    "MARKSMAN_RIFLE,HEAVY_SHOT"
  })
  void eachGunIsAsLoudAsItsKind(final Firearm gun, final HeatSource expected) {
    assertEquals(expected, ShotNoise.sourceOf(Optional.of(gun), Optional.of(Hands.TWO)));
  }

  @ParameterizedTest
  @CsvSource({"ONE,PISTOL_SHOT", "TWO,HEAVY_SHOT"})
  void anotherModsGunGoesByTheHandsItNeeds(final Hands hands, final HeatSource expected) {
    assertEquals(expected, ShotNoise.sourceOf(Optional.empty(), Optional.of(hands)));
  }

  @Test
  void aFirstShotIsAlwaysLoud() {
    assertTrue(ShotNoise.rested(null, 0L));
  }

  @ParameterizedTest
  @CsvSource({"100,100,false", "100,119,false", "100,120,true", "100,50,true"})
  void pistolShotsAddHeatOnceASecond(final long last, final long now, final boolean loud) {
    assertEquals(loud, ShotNoise.rested(last, now));
  }

  @ParameterizedTest
  @CsvSource({
    "true, false, STIRRING",
    "false, false, STIRRING",
    "true, true, ALARM",
    "false, true, STIRRING"
  })
  void aHeardShotStirsAndOnlyABreachingShellInsideRaisesTheAlarm(
      final boolean firedHere, final boolean breaching, final HeatBand expected) {
    assertEquals(expected, ShotNoise.raisesTo(firedHere, breaching));
  }
}
