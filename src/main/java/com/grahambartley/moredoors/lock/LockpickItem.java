package com.grahambartley.moredoors.lock;

import com.grahambartley.moredoors.config.PickTier;
import java.util.List;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class LockpickItem extends Item {

  public static final int PICKS_BEFORE_IT_SNAPS = 24;
  public static final int STEEL_PICK_DURABILITY = 16;
  public static final int MASTER_PICK_DURABILITY = 10;
  public static final String RATING_KEY_PREFIX = "more-doors.pick.rating.";

  private final PickTier rating;

  public LockpickItem(final Settings settings, final PickTier rating, final int durability) {
    super(settings.maxDamage(durability));
    this.rating = rating;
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
