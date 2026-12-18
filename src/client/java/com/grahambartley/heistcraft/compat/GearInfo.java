package com.grahambartley.heistcraft.compat;

import com.grahambartley.heistcraft.vault.kit.gear.HeistGear;
import java.util.List;
import net.minecraft.item.Item;
import net.minecraft.text.Text;

public final class GearInfo {

  private static final String KEY_PREFIX = "heistcraft.info.";

  private GearInfo() {}

  public static List<RecipeViewerInfo> forShippedItems() {
    return List.of(
        page("noisemaker", HeistGear.noisemaker()),
        page("counting_order_uniform", HeistGear.uniform()),
        page("heist_mask", HeistGear.heistMask()),
        page("crowbar", HeistGear.crowbar()),
        page("grappling_hook", HeistGear.grapplingHook()),
        page("breaching_charge", HeistGear.breachingCharge()),
        page("caltrops", HeistGear.caltrops()),
        page("chest_rig", HeistGear.chestRig()),
        page("saddlebags", HeistGear.saddlebags()),
        page("wax_tablet", HeistGear.waxTablet()),
        page("wire_kit", HeistGear.wireKit()));
  }

  private static RecipeViewerInfo page(final String name, final Item item) {
    return new RecipeViewerInfo(name, item, List.of(Text.translatable(KEY_PREFIX + name)));
  }
}
