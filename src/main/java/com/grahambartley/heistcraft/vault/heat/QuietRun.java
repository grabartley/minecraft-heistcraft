package com.grahambartley.heistcraft.vault.heat;

import com.grahambartley.heistcraft.vault.site.HeistClock;
import com.grahambartley.heistcraft.vault.site.VaultRun;
import java.util.Locale;
import java.util.UUID;

public enum QuietRun {
  ON,
  SLIPPING,
  BANKED,
  LOCKERS_OPEN,
  GONE;

  public static QuietRun of(final VaultRun run, final UUID player) {
    if (run.band().atLeast(HeatBand.ALARM)) {
      return LOCKERS_OPEN;
    }
    if (run.quietRun(player)) {
      return BANKED;
    }
    if (run.tookTopPrize(player) || run.clockOf(player).filter(HeistClock::alarmed).isPresent()) {
      return GONE;
    }
    return run.band() == HeatBand.QUIET ? ON : SLIPPING;
  }

  public boolean isShown() {
    return this != GONE;
  }

  public String key() {
    return name().toLowerCase(Locale.ROOT);
  }
}
