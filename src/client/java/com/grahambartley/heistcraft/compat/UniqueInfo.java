package com.grahambartley.heistcraft.compat;

import com.grahambartley.heistcraft.vault.unique.UniqueItems;
import java.util.List;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;

public final class UniqueInfo {

  private static final String KEY_PREFIX = "heistcraft.info.";
  private static final String SOURCE_SUFFIX = ".source";

  private UniqueInfo() {}

  public static List<RecipeViewerInfo> forShippedItems() {
    return UniqueItems.all().stream().map(UniqueInfo::page).toList();
  }

  static List<String> keysFor(final String name) {
    return List.of(KEY_PREFIX + name, KEY_PREFIX + name + SOURCE_SUFFIX);
  }

  private static RecipeViewerInfo page(final Item item) {
    final String name = Registries.ITEM.getId(item).getPath();
    return new RecipeViewerInfo(
        name, item, keysFor(name).stream().<Text>map(Text::translatable).toList());
  }
}
