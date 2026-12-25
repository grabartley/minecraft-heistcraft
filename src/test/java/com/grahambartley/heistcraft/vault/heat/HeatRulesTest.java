package com.grahambartley.heistcraft.vault.heat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.LongStream;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class HeatRulesTest {

  @ParameterizedTest
  @CsvSource({
    "TRESPASS,false",
    "PICKING_SEEN,false",
    "PICKPOCKETING_SEEN,false",
    "FIGHTING,false",
    "EXPLOSIVE_SEEN,false",
    "SNAPPED_PICK,false",
    "GAVE_UP,false",
    "EXTRA_BOX,true",
    "TRIPWIRE,true",
    "LOUD_MOVEMENT,false",
    "DOOR_KICKED,false",
    "SCULK_NOISE,false",
    "FOUND_OPEN,false",
    "PISTOL_SHOT,false",
    "HEAVY_SHOT,false",
    "BODY_FOUND,false",
    "GUARD_OUT,false",
    "GUARD_WOKE,false",
    "BLOOD,false",
    "LAMP_OUT,false",
    "BELL_RUNG,false",
    "DRILL,false",
    "TOP_PRIZE,false",
    "AUDITOR,false",
    "BREACHING_CHARGE,false",
    "EXPLOSIVE,false",
    "COVER_BLOWN,false"
  })
  @DisplayName(
      "every source counts below alarm, and only a tripwire and seen looting count after it")
  void counts(final HeatSource source, final boolean afterAlarm) {
    assertTrue(HeatRules.counts(source, HeatBand.QUIET));
    assertTrue(HeatRules.counts(source, HeatBand.STIRRING));
    assertEquals(afterAlarm, HeatRules.counts(source, HeatBand.ALARM));
    assertEquals(afterAlarm, HeatRules.counts(source, HeatBand.FAILSAFE));
  }

  @Test
  @DisplayName("the table above covers every source")
  void everySourceIsInTheTable() throws NoSuchMethodException {
    final CsvSource table =
        HeatRulesTest.class
            .getDeclaredMethod("counts", HeatSource.class, boolean.class)
            .getAnnotation(CsvSource.class);
    assertEquals(
        Stream.of(HeatSource.values()).map(HeatSource::name).collect(Collectors.toSet()),
        Stream.of(table.value()).map(row -> row.split(",")[0]).collect(Collectors.toSet()));
  }

  @ParameterizedTest
  @CsvSource({"10,100,10", "10,50,5", "10,500,50", "1,10,1", "4,10,1", "0,500,0"})
  @DisplayName("gain scales with the setting, and any at all never falls to nothing")
  void gained(final int amount, final int percent, final int expected) {
    assertEquals(expected, HeatRules.gained(amount, percent));
  }

  @ParameterizedTest(name = "{0} a second with {1} left, from second {2}")
  @CsvSource({
    "1, 1, 0, 8",
    "1, 0.75, 0, 6",
    "1, 0.5, 3, 4",
    "1, 0.25, 0, 2",
    "1, 0.25, 1234567, 2",
    "4, 0.25, 5, 8"
  })
  @DisplayName("a cut heat is spread over the seconds, so eight of them add its share")
  void inSecond(final int perSecond, final double left, final long from, final int inEight) {
    assertEquals(
        inEight,
        LongStream.range(from, from + 8)
            .mapToInt(second -> HeatRules.inSecond(perSecond, left, second))
            .sum());
  }

  @ParameterizedTest
  @CsvSource({"0,5,100,5", "98,5,100,100", "100,1,100,100", "2147483647,5,100,100", "59,45,89,89"})
  @DisplayName("raised heat stops at the highest it may reach")
  void raised(final int heat, final int gain, final int highest, final int expected) {
    assertEquals(expected, HeatRules.raised(heat, gain, highest));
  }

  @ParameterizedTest
  @CsvSource({
    "TRIPWIRE,90,100",
    "EXTRA_BOX,90,100",
    "HEAVY_SHOT,90,89",
    "LOUD_MOVEMENT,90,89",
    "TRESPASS,75,74"
  })
  @DisplayName("only a tripwire and seen looting can carry heat into the failsafe")
  void highestFrom(final HeatSource source, final int failsafeFloor, final int expected) {
    assertEquals(expected, HeatRules.highestFrom(source, failsafeFloor));
  }

  @ParameterizedTest
  @CsvSource({
    "QUIET,false,true",
    "QUIET,true,true",
    "STIRRING,false,true",
    "STIRRING,true,false",
    "ALARM,false,false",
    "ALARM,true,false",
    "FAILSAFE,false,false"
  })
  @DisplayName("heat cools while quiet, and while stirring with no Bellringer running")
  void cools(final HeatBand band, final boolean running, final boolean expected) {
    assertEquals(expected, HeatRules.cools(band, running));
  }

  @ParameterizedTest
  @CsvSource({"100,2", "50,1", "500,10", "0,0"})
  @DisplayName("cooling scales with its setting")
  void coolingTenths(final int percent, final int expected) {
    assertEquals(expected, HeatRules.coolingTenths(percent));
  }

  @ParameterizedTest
  @CsvSource({"0,0,0", "9,0,9", "10,1,0", "27,2,7"})
  @DisplayName("tenths split into whole heat and a remainder")
  void splitsTenths(final int tenths, final int whole, final int left) {
    assertEquals(whole, HeatRules.wholeHeat(tenths));
    assertEquals(left, HeatRules.tenthsLeft(tenths));
  }

  @ParameterizedTest
  @CsvSource({
    "true,0,100,false,true",
    "false,0,100,false,false",
    "false,101,100,false,true",
    "false,100,100,false,false",
    "false,101,100,true,false",
    "true,101,100,true,true"
  })
  @DisplayName(
      "a hold counts as inside until it runs out or a re-arm is due, and being there always counts")
  void countsAsInside(
      final boolean present,
      final long heldUntil,
      final long now,
      final boolean rearmDue,
      final boolean expected) {
    final Map<UUID, Long> holds = heldUntil == 0L ? Map.of() : Map.of(new UUID(0L, 1L), heldUntil);
    assertEquals(expected, HeatRules.countsAsInside(present, holds, now, rearmDue));
  }

  @ParameterizedTest
  @CsvSource({
    "6000,0,5,false,true",
    "5999,0,5,false,false",
    "6000,0,5,true,false",
    "1200,0,1,false,true"
  })
  @DisplayName("heat resets only once nobody has been inside for the whole wait")
  void resets(
      final long now,
      final long last,
      final int minutes,
      final boolean inside,
      final boolean expected) {
    assertEquals(expected, HeatRules.resets(now, last, minutes, inside));
  }
}
