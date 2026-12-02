package com.grahambartley.heistcraft.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class AlarmConfigTest {

  private static final AlarmConfig DEFAULT = AlarmConfig.DEFAULT;

  @Test
  @DisplayName("the defaults are the ones the PRD states")
  void documentedDefaults() {
    assertEquals(new AlarmConfig(true, 32, 100, 200, 8, true), DEFAULT);
  }

  private static Stream<Arguments> clamped() {
    return Stream.of(
        Arguments.of(0, 1, DEFAULT.withAlarmRadius(0).alarmRadius()),
        Arguments.of(65, 64, DEFAULT.withAlarmRadius(65).alarmRadius()),
        Arguments.of(0, 1, DEFAULT.withAlarmVolume(0).alarmVolume()),
        Arguments.of(101, 100, DEFAULT.withAlarmVolume(101).alarmVolume()),
        Arguments.of(19, 20, DEFAULT.withAlarmCooldownTicks(19).alarmCooldownTicks()),
        Arguments.of(6001, 6000, DEFAULT.withAlarmCooldownTicks(6001).alarmCooldownTicks()),
        Arguments.of(-1, 0, DEFAULT.withAlarmDoorbellRadius(-1).alarmDoorbellRadius()),
        Arguments.of(33, 32, DEFAULT.withAlarmDoorbellRadius(33).alarmDoorbellRadius()));
  }

  @ParameterizedTest(name = "{0} is pulled back to {1}")
  @MethodSource("clamped")
  @DisplayName("a value outside the supported range is pulled back into it")
  void valuesAreClamped(final int requested, final int expected, final int actual) {
    assertEquals(expected, actual);
  }

  @Test
  @DisplayName("each change leaves the other settings alone")
  void withersKeepTheRest() {
    assertEquals(new AlarmConfig(false, 32, 100, 200, 8, true), DEFAULT.withAlarmsEnabled(false));
    assertEquals(new AlarmConfig(true, 12, 100, 200, 8, true), DEFAULT.withAlarmRadius(12));
    assertEquals(new AlarmConfig(true, 32, 60, 200, 8, true), DEFAULT.withAlarmVolume(60));
    assertEquals(new AlarmConfig(true, 32, 100, 400, 8, true), DEFAULT.withAlarmCooldownTicks(400));
    assertEquals(new AlarmConfig(true, 32, 100, 200, 0, true), DEFAULT.withAlarmDoorbellRadius(0));
    assertEquals(new AlarmConfig(true, 32, 100, 200, 8, false), DEFAULT.withAlarmOnGiveUp(false));
  }
}
