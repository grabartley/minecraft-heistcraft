package com.grahambartley.heistcraft.gunsmith;

import java.util.Optional;

public enum Firearm {
  SERVICE_PISTOL("service_pistol", 600, RoundKind.PISTOL, 12),
  POCKET_PISTOL("pocket_pistol", 300, RoundKind.PISTOL, 0),
  REVOLVER("revolver", 800, RoundKind.PISTOL, 0),
  PUMP_SHOTGUN("pump_shotgun", 500, RoundKind.SHELL, 0),
  SUBMACHINE_GUN("submachine_gun", 900, RoundKind.PISTOL, 30),
  CARBINE("carbine", 900, RoundKind.RIFLE, 20),
  MARKSMAN_RIFLE("marksman_rifle", 500, RoundKind.RIFLE, 5);

  private final String id;
  private final int durability;
  private final RoundKind rounds;
  private final int magazineCapacity;

  Firearm(
      final String id, final int durability, final RoundKind rounds, final int magazineCapacity) {
    this.id = id;
    this.durability = durability;
    this.rounds = rounds;
    this.magazineCapacity = magazineCapacity;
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

  public Optional<String> magazineId() {
    return magazineCapacity > 0 ? Optional.of(id + "_magazine") : Optional.empty();
  }

  public int magazineCapacity() {
    return magazineCapacity;
  }
}
