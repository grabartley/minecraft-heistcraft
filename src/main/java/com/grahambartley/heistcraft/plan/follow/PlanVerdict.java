package com.grahambartley.heistcraft.plan.follow;

import com.grahambartley.heistcraft.crew.Approach;
import com.grahambartley.heistcraft.crew.PlanChoices;
import java.util.Collection;

public enum PlanVerdict {
  FOLLOWED("followed"),
  WRONG_WAY("broken.way"),
  ALARM_RAISED("broken.alarm"),
  COVER_BLOWN("broken.cover");

  private static final int WHOLE = 100;

  private final String key;

  PlanVerdict(final String key) {
    this.key = key;
  }

  public static PlanVerdict of(final PlanChoices plan, final Collection<PlanVisit> visits) {
    if (!visits.stream()
        .allMatch(visit -> visit.wayIn().filter(plan.wayIn()::equals).isPresent())) {
      return WRONG_WAY;
    }
    if (plan.approach() == Approach.GHOST && visits.stream().anyMatch(PlanVisit::alarmed)) {
      return ALARM_RAISED;
    }
    if (plan.approach() == Approach.CON && visits.stream().anyMatch(PlanVisit::coverBlown)) {
      return COVER_BLOWN;
    }
    return FOLLOWED;
  }

  public static int bonusOn(final int take, final int percent) {
    return (int) Math.ceilDiv((long) take * percent, WHOLE);
  }

  public String key() {
    return key;
  }
}
