package com.grahambartley.heistcraft.awareness;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.vault.heat.HeatSource;
import java.util.Arrays;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CrimeTest {

  @Test
  @DisplayName("each seen crime adds the heat its source names")
  void heatPerCrime() {
    assertEquals(Optional.of(HeatSource.TRESPASS), Crime.TRESPASS.heat());
    assertEquals(Optional.of(HeatSource.PICKING_SEEN), Crime.PICKING.heat());
    assertEquals(Optional.of(HeatSource.FIGHTING), Crime.FIGHTING.heat());
    assertEquals(Optional.of(HeatSource.FIGHTING), Crime.KILLING.heat());
    assertEquals(Optional.of(HeatSource.FIGHTING), Crime.FIRED_GUN.heat());
    assertEquals(Optional.of(HeatSource.EXTRA_BOX), Crime.EXTRA_BOX.heat());
    assertEquals(Optional.of(HeatSource.TOP_PRIZE), Crime.TOP_PRIZE.heat());
    assertEquals(Optional.of(HeatSource.EXPLOSIVE_SEEN), Crime.EXPLOSIVE.heat());
    assertEquals(Optional.of(HeatSource.SNAPPED_PICK), Crime.SNAPPED_PICK.heat());
    assertEquals(Optional.of(HeatSource.GAVE_UP), Crime.GAVE_UP.heat());
    assertEquals(Optional.of(HeatSource.PICKPOCKETING_SEEN), Crime.PICKPOCKETING.heat());
    assertEquals(Optional.empty(), Crime.LOOTED.heat());
    assertEquals(Optional.empty(), Crime.VILLAGE_THEFT.heat());
  }

  @Test
  @DisplayName("only a seen top prize raises heat to alarm")
  void onlyTheTopPrizeRaisesToAlarm() {
    assertEquals(
        Set.of(Crime.TOP_PRIZE),
        Arrays.stream(Crime.values()).filter(Crime::raisesToAlarm).collect(Collectors.toSet()));
  }

  @Test
  @DisplayName("only trespassing, picking a lock and pickpocketing go on")
  void onlySomeGoOn() {
    assertTrue(Crime.TRESPASS.goesOn());
    assertTrue(Crime.PICKING.goesOn());
    assertTrue(Crime.PICKPOCKETING.goesOn());
    assertEquals(3, Arrays.stream(Crime.values()).filter(Crime::goesOn).count());
  }

  @Test
  @DisplayName("only taking a top prize and killing are grave")
  void grave() {
    assertEquals(
        Set.of(Crime.TOP_PRIZE, Crime.KILLING),
        Arrays.stream(Crime.values()).filter(Crime::isGrave).collect(Collectors.toSet()));
  }

  @Test
  @DisplayName("a village minds only a theft from itself, and the Order minds the rest")
  void whoMinds() {
    assertEquals(
        Set.of(Crime.VILLAGE_THEFT),
        Arrays.stream(Crime.values())
            .filter(crime -> crime.mindedBy() == Onlookers.VILLAGE)
            .collect(Collectors.toSet()));
  }
}
