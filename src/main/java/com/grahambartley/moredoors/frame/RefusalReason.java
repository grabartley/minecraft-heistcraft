package com.grahambartley.moredoors.frame;

public enum RefusalReason {
  NOT_AN_OPENING("more-doors.refusal.not_an_opening"),
  NO_GROUND_IN_REACH("more-doors.refusal.no_ground_in_reach"),
  OPENING_TOO_SMALL("more-doors.refusal.opening_too_small"),
  DOORWAY_OBSTRUCTED("more-doors.refusal.doorway_obstructed"),
  NO_ROOM_TO_SWING("more-doors.refusal.no_room_to_swing"),
  NO_FLOOR_TO_SWING_OVER("more-doors.refusal.no_floor_to_swing_over"),
  NO_WALL_TO_SLIDE_INTO("more-doors.refusal.no_wall_to_slide_into"),
  SLIDING_DOORS_DISABLED("more-doors.refusal.sliding_doors_disabled"),
  SOMEONE_IN_THE_WAY("more-doors.refusal.someone_in_the_way"),
  NO_SPACE_TO_LOWER("more-doors.refusal.no_space_to_lower"),
  GATE_LEVERS_DISABLED("more-doors.refusal.gate_levers_disabled"),
  GATE_LEVER_UNLINKED("more-doors.refusal.gate_lever_unlinked"),
  GATE_LEVER_TOO_FAR("more-doors.refusal.gate_lever_too_far"),
  GATE_MISSING("more-doors.refusal.gate_missing"),
  GATE_NOT_LOADED("more-doors.refusal.gate_not_loaded"),
  GATE_LOCKED("more-doors.refusal.gate_locked"),
  NO_FLOOR_FOR_HATCH("more-doors.refusal.no_floor_for_hatch"),
  HATCH_NEEDS_OPEN_SPACE_ABOVE("more-doors.refusal.hatch_needs_open_space_above");

  private final String translationKey;

  RefusalReason(final String translationKey) {
    this.translationKey = translationKey;
  }

  public String translationKey() {
    return translationKey;
  }
}
