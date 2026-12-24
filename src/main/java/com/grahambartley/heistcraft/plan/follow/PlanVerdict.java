package com.grahambartley.heistcraft.plan.follow;

import com.grahambartley.heistcraft.crew.Approach;
import com.grahambartley.heistcraft.crew.PlanChoices;
import java.util.Collection;

public enum PlanVerdict {
  FOLLOWED("followed"),
  WRONG_WAY("broken.way"),
  ALARM_RAISED("broken.alarm"),
  COVER_BLOWN("broken.cover"),
  MISSING_MEMBER("broken.missing");

  private final String key;

  PlanVerdict(final String key) {
    this.key = key;
  }

  public static PlanVerdict of(
      final PlanChoices plan,
      final Collection<PlanVisit> visits,
      final boolean alarmed,
      final boolean coverBlown,
      final boolean anyoneMissing) {
    if (!visits.stream().allMatch(visit -> visit.cameOnlyBy(plan.wayIn()))) {
      return WRONG_WAY;
    }
    if (plan.approach() == Approach.GHOST && alarmed) {
      return ALARM_RAISED;
    }
    if (plan.approach() == Approach.CON && coverBlown) {
      return COVER_BLOWN;
    }
    return anyoneMissing ? MISSING_MEMBER : FOLLOWED;
  }

  public String key() {
    return key;
  }
}
