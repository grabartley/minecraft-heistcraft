package com.grahambartley.heistcraft.item;

import com.grahambartley.heistcraft.block.BaseDoorBlock;
import java.util.List;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Formatting;

public class DyedDoorItem extends BaseDoorItem {

  public static final String UNDYED_KEY = "item.heistcraft.dyed_door.undyed";

  public DyedDoorItem(final BaseDoorBlock block, final Settings settings) {
    super(block, settings);
  }

  public static Text colorName(final ItemStack stack) {
    final DyeColor color = stack.get(DataComponentTypes.BASE_COLOR);
    return color == null
        ? Text.translatable(UNDYED_KEY)
        : Text.translatable("color.minecraft." + color.getName());
  }

  @Override
  public void appendTooltip(
      final ItemStack stack,
      final TooltipContext context,
      final List<Text> tooltip,
      final TooltipType type) {
    tooltip.add(colorName(stack).copy().formatted(Formatting.GRAY));
  }
}
