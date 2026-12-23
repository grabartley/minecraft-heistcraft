package com.grahambartley.heistcraft.plan.board;

public enum PlanRefusal {
  BOARD_EMPTY("board_empty"),
  UNBOUND("unbound"),
  NOTHING_CASED("nothing_cased"),
  OUT_OF_DATE("out_of_date"),
  VAULT_RETIRED("vault_retired"),
  OTHER_CREW("other_crew"),
  NOT_LEADER("not_leader"),
  CREW_INSIDE("crew_inside"),
  COVER_BLOWN("cover_blown"),
  WAY_UNKNOWN("way_unknown"),
  ROLE_MISSING("role_missing"),
  ROLE_FOR_STRANGER("role_for_stranger"),
  GEAR_UNKNOWN("gear_unknown");

  private final String key;

  PlanRefusal(final String key) {
    this.key = key;
  }

  public String key() {
    return key;
  }
}
