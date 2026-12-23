package com.grahambartley.heistcraft.client.lock;

import com.grahambartley.heistcraft.vault.bag.BagLoad;
import com.grahambartley.heistcraft.vault.bag.LootBags;
import com.grahambartley.heistcraft.vault.bag.LootWeights;
import java.util.List;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public final class LootWeightTooltip {

  public static final String WEIGHS_KEY = "heistcraft.loot_bag.weighs";

  private LootWeightTooltip() {}

  public static void register() {
    ItemTooltipCallback.EVENT.register(
        (stack, context, type, lines) -> show(MinecraftClient.getInstance().player, stack, lines));
  }

  private static void show(
      final ClientPlayerEntity carrier, final ItemStack stack, final List<Text> lines) {
    if (carrier == null || LootBags.carriedBy(carrier).findAny().isEmpty()) {
      return;
    }
    final int each = LootWeights.each(carrier.getRegistryManager(), stack);
    if (BagLoad.isHeavy(each)) {
      lines.add(Text.translatable(WEIGHS_KEY, each).formatted(Formatting.GRAY));
    }
  }
}
