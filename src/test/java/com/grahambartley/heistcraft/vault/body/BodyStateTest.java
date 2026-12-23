package com.grahambartley.heistcraft.vault.body;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.vault.heat.HeatSource;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BodyStateTest {

  @ParameterizedTest
  @CsvSource({
    "false,false,UP",
    "false,true,ASLEEP",
    "true,false,KNOCKED_OUT",
    "true,true,KNOCKED_OUT"
  })
  void aLivingGuardIsUpUnlessOut(
      final boolean knockedOut, final boolean asleep, final BodyState expected) {
    assertEquals(expected, BodyState.alive(knockedOut, asleep));
  }

  @ParameterizedTest
  @CsvSource({"0,UP", "1,ASLEEP", "2,KNOCKED_OUT", "3,DEAD", "-1,UP", "4,UP"})
  void anUnknownSyncedStateStandsUp(final int synced, final BodyState expected) {
    assertEquals(expected, BodyState.at(synced));
  }

  @ParameterizedTest
  @CsvSource({"ASLEEP,ASLEEP", "DEAD,DEAD", "'',UP", "BURIED,UP"})
  void aStateIsSavedByName(final String saved, final BodyState expected) {
    assertEquals(expected, BodyState.named(saved));
  }

  @ParameterizedTest
  @CsvSource({"ASLEEP,GUARD_OUT", "KNOCKED_OUT,GUARD_OUT", "DEAD,BODY_FOUND"})
  void onlyADeadBodyIsFoundAsOne(final BodyState state, final HeatSource expected) {
    assertEquals(expected, state.foundAs());
  }
}
