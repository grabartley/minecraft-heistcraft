package com.grahambartley.moredoors.gametest.audit;

public record SiteCase(String structure, String template, int turns, GroundKind ground) {

  public String shape() {
    return structure + " " + template + " turned " + turns;
  }

  public String name() {
    return shape() + " on " + ground;
  }
}
