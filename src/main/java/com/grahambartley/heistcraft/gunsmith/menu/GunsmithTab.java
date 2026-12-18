package com.grahambartley.heistcraft.gunsmith.menu;

public enum GunsmithTab {
  ASSEMBLE("assemble"),
  LOAD("load"),
  MODIFY("modify");

  private final String id;

  GunsmithTab(final String id) {
    this.id = id;
  }

  public String id() {
    return id;
  }

  public String translationKey() {
    return "container.heistcraft.gunsmith_bench." + id;
  }

  public static GunsmithTab byIndex(final int index) {
    final GunsmithTab[] tabs = values();
    return index >= 0 && index < tabs.length ? tabs[index] : ASSEMBLE;
  }
}
