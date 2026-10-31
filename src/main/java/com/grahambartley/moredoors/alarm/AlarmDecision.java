package com.grahambartley.moredoors.alarm;

import com.grahambartley.moredoors.config.AlarmConfig;
import com.grahambartley.moredoors.lock.LockTamper;

public final class AlarmDecision {

  private AlarmDecision() {}

  public static boolean rings(
      final AlarmConfig config, final boolean lockAlarmed, final LockTamper tamper) {
    return config.alarmsEnabled()
        && lockAlarmed
        && (tamper != LockTamper.GAVE_UP || config.alarmOnGiveUp());
  }
}
