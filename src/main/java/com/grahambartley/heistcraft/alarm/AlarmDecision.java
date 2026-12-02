package com.grahambartley.heistcraft.alarm;

import com.grahambartley.heistcraft.config.AlarmConfig;
import com.grahambartley.heistcraft.lock.LockTamper;

public final class AlarmDecision {

  private AlarmDecision() {}

  public static boolean rings(
      final AlarmConfig config, final boolean lockAlarmed, final LockTamper tamper) {
    return config.alarmsEnabled()
        && lockAlarmed
        && (tamper != LockTamper.GAVE_UP || config.alarmOnGiveUp());
  }
}
