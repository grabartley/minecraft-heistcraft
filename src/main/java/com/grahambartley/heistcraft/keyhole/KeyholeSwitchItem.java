package com.grahambartley.heistcraft.keyhole;

import com.grahambartley.heistcraft.lock.LockIdentity;
import com.grahambartley.heistcraft.lock.LockLabel;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class KeyholeSwitchItem extends BlockItem {

  public static final String BOUND_KEY = "heistcraft.keyhole.tooltip.bound";
  public static final String UNBOUND_KEY = "heistcraft.keyhole.tooltip.unbound";

  public KeyholeSwitchItem(final Block block, final Settings settings) {
    super(block, settings);
  }

  @Override
  public void appendTooltip(
      final ItemStack stack,
      final TooltipContext context,
      final List<Text> tooltip,
      final TooltipType type) {
    super.appendTooltip(stack, context, tooltip, type);
    tooltip.add(
        LockIdentity.of(stack)
            .map(id -> Text.translatable(BOUND_KEY, LockLabel.shortIdOf(id)))
            .orElseGet(() -> Text.translatable(UNBOUND_KEY))
            .formatted(Formatting.GRAY));
  }
}
