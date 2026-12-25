package com.grahambartley.heistcraft.compat;

import com.grahambartley.heistcraft.gunsmith.AmmoType;
import com.grahambartley.heistcraft.gunsmith.Firearm;
import com.grahambartley.heistcraft.gunsmith.GunMod;
import com.grahambartley.heistcraft.gunsmith.GunPart;
import com.grahambartley.heistcraft.gunsmith.Gunsmithing;
import com.grahambartley.heistcraft.gunsmith.Round;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.item.Item;
import net.minecraft.text.Text;

public final class GunsmithInfo {

  private static final String KEY_PREFIX = "heistcraft.info.";
  private static final String HINT_PREFIX = "heistcraft.hint.";
  public static final String BENCH_KEY = KEY_PREFIX + "gunsmith_bench";
  public static final String BENCH_RETURNS_KEY = KEY_PREFIX + "gunsmith_bench.returns";
  public static final String PART_KEY = KEY_PREFIX + "gun_part";
  public static final String RARE_PART_KEY = KEY_PREFIX + "rare_gun_part";
  public static final String GUN_KEY = KEY_PREFIX + "gun";
  public static final String DART_GUN_KEY = KEY_PREFIX + "dart_gun";
  public static final String GUN_FEED_KEY = KEY_PREFIX + "gun_feed";
  public static final String SPEEDLOADER_KEY = KEY_PREFIX + "speedloader";
  public static final String GUN_OIL_KEY = KEY_PREFIX + "gun_oil";
  public static final String ROUND_KEY = KEY_PREFIX + "round";
  public static final String DART_KEY = KEY_PREFIX + "round_dart";
  public static final String GADGET_ROUND_KEY = KEY_PREFIX + "round_gadget";
  public static final String VARIANT_KEY = KEY_PREFIX + "round_variant";
  public static final String SILVER_KEY = KEY_PREFIX + "round_silver";

  public static final String MOD_KEY = KEY_PREFIX + "gun_mod";
  public static final String BENCH_MOD_KEY = KEY_PREFIX + "gun_mod.bench";
  public static final String RARE_MOD_KEY = KEY_PREFIX + "gun_mod.rare";
  public static final String WORN_MOD_KEY = KEY_PREFIX + "gun_mod.worn";

  private GunsmithInfo() {}

  public static List<RecipeViewerInfo> forShippedItems() {
    final List<RecipeViewerInfo> pages = new ArrayList<>();
    pages.add(
        page(
            Gunsmithing.BENCH_NAME,
            Gunsmithing.benchItem(),
            List.of(BENCH_KEY, BENCH_RETURNS_KEY)));
    for (final GunPart part : GunPart.values()) {
      pages.add(page(part.id(), Gunsmithing.part(part), keysFor(part)));
    }
    for (final Firearm gun : Firearm.values()) {
      pages.add(page(gun.id(), Gunsmithing.gun(gun), keysFor(gun)));
    }
    pages.add(
        page(Gunsmithing.SPEEDLOADER_NAME, Gunsmithing.speedloader(), List.of(SPEEDLOADER_KEY)));
    pages.add(page(Gunsmithing.GUN_OIL_NAME, Gunsmithing.gunOil(), List.of(GUN_OIL_KEY)));
    for (final Round round : Round.values()) {
      pages.add(page(round.id(), Gunsmithing.round(round), keysFor(round)));
    }
    for (final GunMod mod : GunMod.values()) {
      pages.add(page(mod.id(), Gunsmithing.mod(mod), keysFor(mod)));
    }
    return List.copyOf(pages);
  }

  public static List<String> keysFor(final GunMod mod) {
    final String source =
        switch (mod) {
          case WORN_SUPPRESSOR -> WORN_MOD_KEY;
          default -> mod.crafted() ? BENCH_MOD_KEY : RARE_MOD_KEY;
        };
    return List.of(HINT_PREFIX + mod.id(), MOD_KEY, source);
  }

  public static List<String> keysFor(final GunPart part) {
    return List.of(part.crafted() ? PART_KEY : RARE_PART_KEY);
  }

  public static List<String> keysFor(final Firearm gun) {
    return switch (gun) {
      case TRANQUILLISER_PISTOL -> List.of(DART_GUN_KEY, GUN_KEY, GUN_FEED_KEY);
      case REDSTONE_JAMMER, NET_LAUNCHER, HARPOON_GUN, PAINT_MARKER, FLARE_GUN, GAS_LAUNCHER ->
          List.of(KEY_PREFIX + gun.id(), GUN_KEY, GUN_FEED_KEY);
      case LEDGER_GUN -> List.of(KEY_PREFIX + gun.id(), GUN_FEED_KEY);
      default -> List.of(GUN_KEY, GUN_FEED_KEY);
    };
  }

  public static List<String> keysFor(final Round round) {
    return switch (round.kind()) {
      case DART -> List.of(DART_KEY);
      case JAMMER_DART, NET, HARPOON, PAINT, FLARE -> List.of(GADGET_ROUND_KEY);
      default -> loadedKeys(round.type());
    };
  }

  private static List<String> loadedKeys(final AmmoType type) {
    return switch (type) {
      case STANDARD -> List.of(ROUND_KEY);
      case SILVER -> List.of(VARIANT_KEY, SILVER_KEY);
      case SUBSONIC, HOLLOW_POINT, ARMOUR_PIERCING, RUBBER, BREACHING, TRACER ->
          List.of(VARIANT_KEY + "." + type.id(), VARIANT_KEY);
    };
  }

  private static RecipeViewerInfo page(
      final String name, final Item item, final List<String> keys) {
    return new RecipeViewerInfo(name, item, keys.stream().<Text>map(Text::translatable).toList());
  }
}
