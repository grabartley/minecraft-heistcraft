package com.grahambartley.heistcraft.hearing;

import com.grahambartley.shared.guns.api.GunStat;
import com.grahambartley.shared.guns.api.GunStats;
import java.util.List;

public record Earshot<T>(List<Listener<T>> listeners) {

  public static double of(final GunStats stats) {
    return stats.flag(GunStat.SUPPRESSED) ? 0.0 : Math.max(0.0, stats.get(GunStat.HEARD_AT));
  }

  public static boolean reaches(final double squaredDistance, final double heardAt) {
    return heardAt > 0.0 && squaredDistance <= heardAt * heardAt;
  }

  public List<T> within(final double heardAt) {
    return listeners.stream()
        .filter(listener -> reaches(listener.squaredDistance(), heardAt))
        .map(Listener::who)
        .distinct()
        .toList();
  }

  public record Listener<T>(T who, double squaredDistance) {}
}
