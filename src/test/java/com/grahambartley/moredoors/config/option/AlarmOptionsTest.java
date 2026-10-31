package com.grahambartley.moredoors.config.option;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import com.grahambartley.moredoors.config.AlarmConfig;
import com.grahambartley.moredoors.config.MoreDoorsConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class AlarmOptionsTest {

  private static final MoreDoorsConfig CUSTOM =
      MoreDoorsConfig.DEFAULT.withAlarms(new AlarmConfig(false, 12, 60, 400, 0, false));

  private static ConfigOption<MoreDoorsConfig> option(final String id) {
    return AlarmOptions.section().option(id).orElseThrow();
  }

  @ParameterizedTest
  @CsvSource({
    "alarms.alarmsEnabled,false",
    "alarms.alarmRadius,12",
    "alarms.alarmVolume,60",
    "alarms.alarmCooldownTicks,400",
    "alarms.alarmDoorbellRadius,0",
    "alarms.alarmOnGiveUp,false"
  })
  @DisplayName("each option reads its own value out of the config")
  void readsItsOwnValue(final String id, final String value) {
    assertEquals(value, option(id).displayValue(CUSTOM));
  }

  @ParameterizedTest
  @CsvSource({
    "alarms.alarmsEnabled,true",
    "alarms.alarmRadius,32",
    "alarms.alarmVolume,100",
    "alarms.alarmCooldownTicks,200",
    "alarms.alarmDoorbellRadius,8",
    "alarms.alarmOnGiveUp,true"
  })
  @DisplayName("each option writes its own value")
  @SuppressWarnings("unchecked")
  void writesItsOwnValue(final String id, final String value) {
    final ConfigChange<MoreDoorsConfig> change = option(id).propose(CUSTOM, value);

    assertEquals(
        value,
        option(id)
            .displayValue(
                ((ConfigChange.Accepted<MoreDoorsConfig>)
                        assertInstanceOf(ConfigChange.Accepted.class, change))
                    .value()));
  }

  @ParameterizedTest
  @CsvSource({
    "alarms.alarmRadius,0",
    "alarms.alarmRadius,65",
    "alarms.alarmVolume,0",
    "alarms.alarmVolume,101",
    "alarms.alarmCooldownTicks,19",
    "alarms.alarmCooldownTicks,6001",
    "alarms.alarmDoorbellRadius,-1",
    "alarms.alarmDoorbellRadius,33"
  })
  @DisplayName("a value outside the range is refused")
  void refusesOutOfRange(final String id, final String value) {
    assertInstanceOf(ConfigChange.Rejected.class, option(id).propose(CUSTOM, value));
  }
}
