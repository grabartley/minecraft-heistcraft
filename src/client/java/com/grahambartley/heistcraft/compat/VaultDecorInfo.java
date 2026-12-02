package com.grahambartley.heistcraft.compat;

import com.grahambartley.heistcraft.vault.decor.VaultDecorBlocks;
import java.util.List;
import net.minecraft.item.Item;
import net.minecraft.text.Text;

public final class VaultDecorInfo {

  private static final String KEY_PREFIX = "heistcraft.info.";
  private static final List<String> NAMES =
      List.of(
          VaultDecorBlocks.LEDGER_STACK,
          VaultDecorBlocks.COIN_TRAY,
          VaultDecorBlocks.KEY_RACK,
          VaultDecorBlocks.TELLER_GRILLE);

  private VaultDecorInfo() {}

  public static List<RecipeViewerInfo> forShippedItems() {
    final List<Item> items = VaultDecorBlocks.items();
    return java.util.stream.IntStream.range(0, NAMES.size())
        .mapToObj(
            index ->
                new RecipeViewerInfo(
                    NAMES.get(index),
                    items.get(index),
                    List.of(
                        Text.translatable(KEY_PREFIX + NAMES.get(index) + ".use"),
                        Text.translatable(KEY_PREFIX + NAMES.get(index) + ".source"))))
        .toList();
  }
}
