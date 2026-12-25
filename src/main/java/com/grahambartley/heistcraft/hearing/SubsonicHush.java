package com.grahambartley.heistcraft.hearing;

import com.grahambartley.heistcraft.gunsmith.AmmoType;
import com.grahambartley.heistcraft.gunsmith.Gunsmithing;
import com.grahambartley.heistcraft.gunsmith.Round;
import com.grahambartley.shared.guns.api.GunContents;
import com.grahambartley.shared.guns.api.GunEvents;
import com.grahambartley.shared.guns.api.GunStat;
import com.grahambartley.shared.guns.api.GunStats;
import java.util.Optional;

public final class SubsonicHush {

  private static final double SUPPRESSED_HEARD_AT = 4.0;

  private SubsonicHush() {}

  public static void register() {
    GunEvents.STATS.register(
        (holder, gun, stats) ->
            over(Gunsmithing.roundOf(GunContents.of(gun).chamber().getItem()), stats));
  }

  public static GunStats over(final Optional<Round> chambered, final GunStats stats) {
    final boolean subsonic =
        chambered.filter(round -> round.type() == AmmoType.SUBSONIC).isPresent();
    return subsonic && stats.flag(GunStat.SUPPRESSED)
        ? stats.with(GunStat.HEARD_AT, SUPPRESSED_HEARD_AT)
        : stats;
  }
}
