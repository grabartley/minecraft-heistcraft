package com.grahambartley.heistcraft.alarm;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.config.AlarmConfig;
import com.grahambartley.heistcraft.lock.LockTamper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class AlarmDecisionTest {

  @ParameterizedTest(name = "{0}, alarms on {1}, on give up {2}, alarmed {3}")
  @CsvSource({
    "SNAPPED,true,true,true,true",
    "SNAPPED,true,true,true,true",
    "GAVE_UP,true,true,true,true",
    "SNAPPED,true,false,true,true",
    "SNAPPED,true,false,true,true",
    "GAVE_UP,true,false,true,false",
    "SNAPPED,false,true,true,false",
    "SNAPPED,true,true,false,false"
  })
  @DisplayName("an alarmed lock rings for failure, unless a setting says not to")
  void decides(
      final LockTamper tamper,
      final boolean enabled,
      final boolean onGiveUp,
      final boolean alarmed,
      final boolean expected) {
    final AlarmConfig config =
        AlarmConfig.DEFAULT.withAlarmsEnabled(enabled).withAlarmOnGiveUp(onGiveUp);

    assertEquals(expected, AlarmDecision.rings(config, alarmed, tamper));
  }
}
