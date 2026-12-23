package com.grahambartley.heistcraft.gunsmith;

import net.minecraft.item.Item;
import net.minecraft.util.Rarity;

public enum Firearm {
  SERVICE_PISTOL("service_pistol", 600, RoundKind.PISTOL),
  POCKET_PISTOL("pocket_pistol", 300, RoundKind.PISTOL),
  REVOLVER("revolver", 800, RoundKind.PISTOL),
  PUMP_SHOTGUN("pump_shotgun", 500, RoundKind.SHELL),
  SUBMACHINE_GUN("submachine_gun", 900, RoundKind.PISTOL),
  CARBINE("carbine", 900, RoundKind.RIFLE),
  MARKSMAN_RIFLE("marksman_rifle", 500, RoundKind.RIFLE),
  TRANQUILLISER_PISTOL("tranquilliser_pistol", 300, RoundKind.DART),
  REDSTONE_JAMMER("redstone_jammer", 200, RoundKind.JAMMER_DART),
  NET_LAUNCHER("net_launcher", 200, RoundKind.NET),
  HARPOON_GUN("harpoon_gun", 200, RoundKind.HARPOON),
  PAINT_MARKER("paint_marker", 400, RoundKind.PAINT),
  FLARE_GUN("flare_gun", 150, RoundKind.FLARE),
  GAS_LAUNCHER("gas_launcher", 200, RoundKind.GAS),
  LEDGER_GUN("ledger_gun", 800, RoundKind.PISTOL);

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

  public boolean prize() {
    return this == LEDGER_GUN;
  }

  Item.Settings settings() {
    final Item.Settings settings = new Item.Settings().maxDamage(durability);
    return prize() ? settings.rarity(Rarity.EPIC).fireproof() : settings;
  }
}
