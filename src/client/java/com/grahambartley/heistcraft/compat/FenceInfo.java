package com.grahambartley.heistcraft.compat;

import com.grahambartley.heistcraft.fence.Fences;
import java.util.List;
import net.minecraft.item.Item;
import net.minecraft.text.Text;

public final class FenceInfo {

  private static final String KEY_PREFIX = "heistcraft.info.";

  private FenceInfo() {}

  public static List<RecipeViewerInfo> forShippedItems() {
    return List.of(
        page("fence_ledger", Fences.ledgerItem(), "fence.who"),
        page("lock_oil", Fences.lockOil(), "lock_oil"),
        page("soft_boots", Fences.softBoots(), "soft_boots"),
        page("manacles", Fences.manacles(), "manacles"),
        page("fence_signet", Fences.signet(), "fence_signet"));
  }

  private static RecipeViewerInfo page(final String name, final Item item, final String key) {
    return new RecipeViewerInfo(name, item, List.of(Text.translatable(KEY_PREFIX + key)));
  }
}
