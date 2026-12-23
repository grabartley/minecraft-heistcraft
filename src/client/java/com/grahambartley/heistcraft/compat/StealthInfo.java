package com.grahambartley.heistcraft.compat;

import com.grahambartley.heistcraft.stealth.StealthWeapons;
import java.util.List;
import net.minecraft.item.Item;
import net.minecraft.text.Text;

public final class StealthInfo {

  private static final String KEY_PREFIX = "heistcraft.info.";
  public static final String UNAWARE_KEY = KEY_PREFIX + "stealth_unaware";

  private StealthInfo() {}

  public static List<RecipeViewerInfo> forShippedItems() {
    return List.of(
        page(StealthWeapons.COSH_NAME, StealthWeapons.cosh()),
        page(StealthWeapons.KNIFE_NAME, StealthWeapons.throwingKnife()),
        page(StealthWeapons.WIRE_NAME, StealthWeapons.fibreWire()));
  }

  public static List<String> keysFor(final String weapon) {
    return List.of(KEY_PREFIX + weapon, UNAWARE_KEY);
  }

  private static RecipeViewerInfo page(final String name, final Item item) {
    return new RecipeViewerInfo(
        name, item, keysFor(name).stream().<Text>map(Text::translatable).toList());
  }
}
