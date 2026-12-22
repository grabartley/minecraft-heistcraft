package com.grahambartley.heistcraft.fence;

import java.util.List;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.village.TradeOffer;

public final class FenceNotice {

  private FenceNotice() {}

  static ItemStack stack() {
    final ItemStack notice = new ItemStack(Items.PAPER);
    notice.set(DataComponentTypes.ITEM_NAME, Text.translatable("heistcraft.fence.wanted_notice"));
    notice.set(
        DataComponentTypes.LORE,
        new LoreComponent(
            List.of(
                Text.translatable("heistcraft.fence.wanted_notice.description")
                    .styled(style -> style.withItalic(false).withColor(Formatting.GRAY)))));
    return notice;
  }

  public static boolean isSoldBy(final TradeOffer offer) {
    return ItemStack.areItemsAndComponentsEqual(offer.getSellItem(), stack());
  }
}
