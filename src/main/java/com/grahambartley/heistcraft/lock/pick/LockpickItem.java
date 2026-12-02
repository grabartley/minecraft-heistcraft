package com.grahambartley.heistcraft.lock.pick;

import com.grahambartley.heistcraft.config.PickTier;
import java.util.List;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.MathHelper;

public class LockpickItem extends Item {

  public static final int PICKS_BEFORE_IT_SNAPS = 24;
  public static final int STEEL_PICK_DURABILITY = 16;
  public static final int MASTER_PICK_DURABILITY = 10;
  public static final String RATING_KEY_PREFIX = "heistcraft.pick.rating.";

  public static final int MAX_STACK = 16;

  private static final int BAR_STEPS = 13;
  private static final float BAR_HUE_THIRD = 3.0f;

  private final PickTier rating;
  private final int durability;

  public LockpickItem(final Settings settings, final PickTier rating, final int durability) {
    super(settings.maxCount(MAX_STACK));
    this.rating = rating;
    this.durability = durability;
  }

  public int durability() {
    return durability;
  }

  @Override
  public boolean isItemBarVisible(final ItemStack stack) {
    return Lockpicks.conditionOf(stack).isWorn();
  }

  @Override
  public int getItemBarStep(final ItemStack stack) {
    return Math.round(BAR_STEPS * Lockpicks.conditionOf(stack).fraction());
  }

  @Override
  public int getItemBarColor(final ItemStack stack) {
    return MathHelper.hsvToRgb(Lockpicks.conditionOf(stack).fraction() / BAR_HUE_THIRD, 1.0f, 1.0f);
  }

  public PickTier rating() {
    return rating;
  }

  public boolean scrapes() {
    return true;
  }

  public static String ratingKeyOf(final PickTier rating) {
    return RATING_KEY_PREFIX + rating.optionName();
  }

  @Override
  public void appendTooltip(
      final ItemStack stack,
      final TooltipContext context,
      final List<Text> lines,
      final TooltipType type) {
    lines.add(Text.translatable(ratingKeyOf(rating)).formatted(Formatting.GRAY));
  }
}
