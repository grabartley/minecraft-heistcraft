package com.grahambartley.heistcraft.config;

public enum PickTier {
  GOLD("gold"),
  COPPER("copper"),
  IRON("iron"),
  DIAMOND("diamond");

  private final String optionName;

  PickTier(final String optionName) {
    this.optionName = optionName;
  }

  public String optionName() {
    return optionName;
  }
}
