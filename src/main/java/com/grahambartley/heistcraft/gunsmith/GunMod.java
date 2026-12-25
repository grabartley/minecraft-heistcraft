package com.grahambartley.heistcraft.gunsmith;

import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.item.Item;

public enum GunMod {
  SUPPRESSOR("suppressor", false, 150),
  HEAVY_SUPPRESSOR("heavy_suppressor", false, 300),
  WORN_SUPPRESSOR("worn_suppressor", false),
  COMPENSATOR("compensator", true),
  FLASH_HIDER("flash_hider", true),
  CHOKE("choke", true),
  RED_DOT("red_dot", true),
  SCOPE_4X("scope_4x", false),
  SCOPE_8X("scope_8x", false),
  SCULK_LENS("sculk_lens", false),
  LASER_SIGHT("laser_sight", true),
  FLASHLIGHT("flashlight", true),
  WEAPON_GRIP("weapon_grip", true),
  BAYONET("bayonet", true),
  EXTENDED_MAGAZINE("extended_magazine", true),
  DRUM_MAGAZINE("drum_magazine", false),
  QUICK_RELEASE_MAGAZINE("quick_release_magazine", false),
  LONG_BARREL_KIT("long_barrel_kit", true),
  SHORT_BARREL_KIT("short_barrel_kit", true),
  MATCH_GRADE_BARREL("match_grade_barrel", false),
  FOLDING_STOCK("folding_stock", true),
  PADDED_STOCK("padded_stock", true),
  MARKSMAN_STOCK("marksman_stock", false),
  NETHERITE_FINISH("netherite_finish", true),
  CAMO_FINISH("camo_finish", true),
  ENGRAVED_FINISH("engraved_finish", true);

  private static final Set<String> IDS =
      Stream.of(values()).map(GunMod::id).collect(Collectors.toUnmodifiableSet());

  private final String id;
  private final boolean crafted;
  private final int shots;

  GunMod(final String id, final boolean crafted) {
    this(id, crafted, 0);
  }

  GunMod(final String id, final boolean crafted, final int shots) {
    this.id = id;
    this.crafted = crafted;
    this.shots = shots;
  }

  public static boolean isId(final String name) {
    return IDS.contains(name);
  }

  public String id() {
    return id;
  }

  public boolean crafted() {
    return crafted;
  }

  Item.Settings settings() {
    final Item.Settings settings = new Item.Settings();
    return shots > 0 ? settings.maxDamage(shots) : settings.maxCount(1);
  }
}
