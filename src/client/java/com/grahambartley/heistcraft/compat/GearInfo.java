package com.grahambartley.heistcraft.compat;

import com.grahambartley.heistcraft.plan.Blueprints;
import com.grahambartley.heistcraft.plan.board.PlanBoards;
import com.grahambartley.heistcraft.vault.bag.LootBags;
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
        page("breaching_charge", HeistGear.breachingCharge()),
        page("caltrops", HeistGear.caltrops()),
        new RecipeViewerInfo(
            LootBags.NAME,
            LootBags.item(),
            List.of(
                Text.translatable(KEY_PREFIX + "loot_bag.holds"),
                Text.translatable(KEY_PREFIX + "loot_bag.carry"))),
        page("wax_tablet", HeistGear.waxTablet()),
        page("wire_kit", HeistGear.wireKit()),
        page("glass_cutter", HeistGear.glassCutter()),
        page("grappling_hook", HeistGear.grapplingHook()),
        page("blueprint", Blueprints.blueprint()),
        page("plan_board", PlanBoards.item()));
  }

  private static RecipeViewerInfo page(final String name, final Item item) {
    return new RecipeViewerInfo(name, item, List.of(Text.translatable(KEY_PREFIX + name)));
  }
}
