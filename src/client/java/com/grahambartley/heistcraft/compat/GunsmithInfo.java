package com.grahambartley.heistcraft.compat;

import com.grahambartley.heistcraft.gunsmith.Firearm;
import com.grahambartley.heistcraft.gunsmith.GunPart;
import com.grahambartley.heistcraft.gunsmith.Gunsmithing;
import com.grahambartley.heistcraft.gunsmith.Round;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.item.Item;
import net.minecraft.text.Text;

public final class GunsmithInfo {

  private static final String KEY_PREFIX = "heistcraft.info.";
  public static final String BENCH_TABS_KEY = KEY_PREFIX + "gunsmith_bench.tabs";
  public static final String BENCH_RETURNS_KEY = KEY_PREFIX + "gunsmith_bench.returns";
  public static final String PART_KEY = KEY_PREFIX + "gun_part";
  public static final String RARE_PART_KEY = KEY_PREFIX + "rare_gun_part";
  public static final String GUN_KEY = KEY_PREFIX + "gun";
  public static final String MAGAZINE_FEED_KEY = KEY_PREFIX + "gun_feed.magazine";
  public static final String HAND_FEED_KEY = KEY_PREFIX + "gun_feed.by_hand";
  public static final String MAGAZINE_KEY = KEY_PREFIX + "magazine";
  public static final String SPEEDLOADER_KEY = KEY_PREFIX + "speedloader";
  public static final String ROUND_KEY = KEY_PREFIX + "round";
  public static final String VARIANT_KEY = KEY_PREFIX + "round_variant";
  public static final String SILVER_KEY = KEY_PREFIX + "round_silver";

  private GunsmithInfo() {}

  public static List<RecipeViewerInfo> forShippedItems() {
    final List<RecipeViewerInfo> pages = new ArrayList<>();
    pages.add(
        page(
            Gunsmithing.BENCH_NAME,
            Gunsmithing.benchItem(),
            List.of(BENCH_TABS_KEY, BENCH_RETURNS_KEY)));
    for (final GunPart part : GunPart.values()) {
      pages.add(page(part.id(), Gunsmithing.part(part), keysFor(part)));
    }
    for (final Firearm gun : Firearm.values()) {
      pages.add(page(gun.id(), Gunsmithing.gun(gun), keysFor(gun)));
      gun.magazineId()
          .ifPresent(
              name ->
                  pages.add(
                      page(name, Gunsmithing.magazine(gun).orElseThrow(), List.of(MAGAZINE_KEY))));
    }
    pages.add(
        page(Gunsmithing.SPEEDLOADER_NAME, Gunsmithing.speedloader(), List.of(SPEEDLOADER_KEY)));
    for (final Round round : Round.values()) {
      pages.add(page(round.id(), Gunsmithing.round(round), keysFor(round)));
    }
    return List.copyOf(pages);
  }

  public static List<String> keysFor(final GunPart part) {
    return List.of(part.crafted() ? PART_KEY : RARE_PART_KEY);
  }

  public static List<String> keysFor(final Firearm gun) {
    return List.of(GUN_KEY, gun.magazineId().isPresent() ? MAGAZINE_FEED_KEY : HAND_FEED_KEY);
  }

  public static List<String> keysFor(final Round round) {
    final List<String> keys = new ArrayList<>();
    keys.add(round.standard() ? ROUND_KEY : VARIANT_KEY);
    if (round.silver()) {
      keys.add(SILVER_KEY);
    }
    return List.copyOf(keys);
  }

  private static RecipeViewerInfo page(
      final String name, final Item item, final List<String> keys) {
    return new RecipeViewerInfo(name, item, keys.stream().<Text>map(Text::translatable).toList());
  }
}
