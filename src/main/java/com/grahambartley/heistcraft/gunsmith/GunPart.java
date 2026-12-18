package com.grahambartley.heistcraft.gunsmith;

public enum GunPart {
  FRAME("gun_frame", true),
  SHORT_BARREL("short_barrel", true),
  LONG_BARREL("long_barrel", true),
  TRIGGER_GROUP("trigger_group", true),
  SPRING("gun_spring", true),
  STOCK("gun_stock", true),
  AUTOMATIC_SEAR("automatic_sear", false),
  RIFLED_BARREL("rifled_barrel", false),
  PRECISION_BOLT("precision_bolt", false);

  private final String id;
  private final boolean crafted;

  GunPart(final String id, final boolean crafted) {
    this.id = id;
    this.crafted = crafted;
  }

  public String id() {
    return id;
  }

  public boolean crafted() {
    return crafted;
  }
}
