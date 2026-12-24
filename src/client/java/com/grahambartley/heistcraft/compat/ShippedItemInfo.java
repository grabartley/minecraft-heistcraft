package com.grahambartley.heistcraft.compat;

import com.grahambartley.heistcraft.hatch.ModHatches;
import java.util.List;
import java.util.stream.Stream;

public final class ShippedItemInfo {

  private ShippedItemInfo() {}

  public static List<RecipeViewerInfo> all() {
    return Stream.of(
            AccessoryInfo.forShippedItems(AccessoryItems.shipped()),
            HatchInfo.forHatches(ModHatches.hatches()),
            VaultItemInfo.forShippedItems(),
            UniqueInfo.forShippedItems(),
            VaultKitInfo.forShippedItems(),
            GearInfo.forShippedItems(),
            VaultDecorInfo.forShippedItems(),
            FenceInfo.forShippedItems(),
            GunsmithInfo.forShippedItems(),
            ExplosiveInfo.forShippedItems(),
            StealthInfo.forShippedItems())
        .flatMap(List::stream)
        .toList();
  }
}
