package com.grahambartley.heistcraft.gunsmith;

public enum Firearm {
  SERVICE_PISTOL("service_pistol", 600, RoundKind.PISTOL),
  POCKET_PISTOL("pocket_pistol", 300, RoundKind.PISTOL),
  REVOLVER("revolver", 800, RoundKind.PISTOL),
  PUMP_SHOTGUN("pump_shotgun", 500, RoundKind.SHELL),
  SUBMACHINE_GUN("submachine_gun", 900, RoundKind.PISTOL),
  CARBINE("carbine", 900, RoundKind.RIFLE),
  MARKSMAN_RIFLE("marksman_rifle", 500, RoundKind.RIFLE),
  TRANQUILLISER_PISTOL("tranquilliser_pistol", 300, RoundKind.DART);

  private final String id;
  private final int durability;
  private final RoundKind rounds;

  Firearm(final String id, final int durability, final RoundKind rounds) {
    this.id = id;
    this.durability = durability;
    this.rounds = rounds;
  }

  public String id() {
    return id;
  }

  public int durability() {
    return durability;
  }

  public RoundKind rounds() {
    return rounds;
  }
}
