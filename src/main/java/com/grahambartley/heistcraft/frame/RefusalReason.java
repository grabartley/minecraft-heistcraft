package com.grahambartley.heistcraft.frame;

public enum RefusalReason {
  NOT_AN_OPENING("heistcraft.refusal.not_an_opening"),
  NO_GROUND_IN_REACH("heistcraft.refusal.no_ground_in_reach"),
  OPENING_TOO_SMALL("heistcraft.refusal.opening_too_small"),
  DOORWAY_OBSTRUCTED("heistcraft.refusal.doorway_obstructed"),
  NO_ROOM_TO_SWING("heistcraft.refusal.no_room_to_swing"),
  NO_FLOOR_TO_SWING_OVER("heistcraft.refusal.no_floor_to_swing_over"),
  NO_WALL_TO_SLIDE_INTO("heistcraft.refusal.no_wall_to_slide_into"),
  SLIDING_DOORS_DISABLED("heistcraft.refusal.sliding_doors_disabled"),
  SOMEONE_IN_THE_WAY("heistcraft.refusal.someone_in_the_way"),
  NO_SPACE_TO_LOWER("heistcraft.refusal.no_space_to_lower"),
  GATE_LEVERS_DISABLED("heistcraft.refusal.gate_levers_disabled"),
  GATE_LEVER_UNLINKED("heistcraft.refusal.gate_lever_unlinked"),
  GATE_LEVER_TOO_FAR("heistcraft.refusal.gate_lever_too_far"),
  GATE_MISSING("heistcraft.refusal.gate_missing"),
  GATE_NOT_LOADED("heistcraft.refusal.gate_not_loaded"),
  GATE_LOCKED("heistcraft.refusal.gate_locked"),
  NO_FLOOR_FOR_HATCH("heistcraft.refusal.no_floor_for_hatch"),
  HATCH_NEEDS_OPEN_SPACE_ABOVE("heistcraft.refusal.hatch_needs_open_space_above");

  private final String translationKey;

  RefusalReason(final String translationKey) {
    this.translationKey = translationKey;
  }

  public String translationKey() {
    return translationKey;
  }
}
