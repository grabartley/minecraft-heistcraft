package com.grahambartley.moredoors.frame;

public enum RefusalReason {
  NOT_AN_OPENING("more-doors.refusal.not_an_opening"),
  NO_GROUND_IN_REACH("more-doors.refusal.no_ground_in_reach"),
  OPENING_TOO_SMALL("more-doors.refusal.opening_too_small"),
  DOORWAY_OBSTRUCTED("more-doors.refusal.doorway_obstructed"),
  NO_ROOM_TO_SWING("more-doors.refusal.no_room_to_swing"),
  NO_FLOOR_TO_SWING_OVER("more-doors.refusal.no_floor_to_swing_over");

  private final String translationKey;

  RefusalReason(final String translationKey) {
    this.translationKey = translationKey;
  }

  public String translationKey() {
    return translationKey;
  }
}
