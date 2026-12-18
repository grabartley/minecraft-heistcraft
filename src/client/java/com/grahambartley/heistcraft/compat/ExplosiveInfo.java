package com.grahambartley.heistcraft.compat;

import com.grahambartley.heistcraft.explosive.Explosives;
import com.grahambartley.heistcraft.explosive.Grenade;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.item.Item;
import net.minecraft.text.Text;

public final class ExplosiveInfo {

  private static final String KEY_PREFIX = "heistcraft.info.";
  public static final String THROWING_KEY = KEY_PREFIX + "explosive_throwing";

  private ExplosiveInfo() {}

  public static List<RecipeViewerInfo> forShippedItems() {
    final List<RecipeViewerInfo> pages = new ArrayList<>();
    for (final Grenade grenade : Grenade.values()) {
      pages.add(page(grenade.id(), Explosives.grenade(grenade), true));
    }
    pages.add(page(Explosives.STICKY_BOMB_NAME, Explosives.stickyBomb(), true));
    pages.add(page(Explosives.DETONATOR_NAME, Explosives.detonator(), false));
    return List.copyOf(pages);
  }

  private static RecipeViewerInfo page(final String name, final Item item, final boolean thrown) {
    final List<Text> lines = new ArrayList<>();
    lines.add(Text.translatable(KEY_PREFIX + name));
    if (thrown) {
      lines.add(Text.translatable(THROWING_KEY));
    }
    return new RecipeViewerInfo(name, item, List.copyOf(lines));
  }
}
