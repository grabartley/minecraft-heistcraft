package com.grahambartley.moredoors.frame;

public enum RefusalReason {
  NOT_AN_OPENING("more-doors.refusal.not_an_opening"),
  NO_GROUND_IN_REACH("more-doors.refusal.no_ground_in_reach"),
  OPENING_TOO_SMALL("more-doors.refusal.opening_too_small");

  private final String translationKey;

  RefusalReason(final String translationKey) {
    this.translationKey = translationKey;
  }

  public String translationKey() {
    return translationKey;
  }
}
