package com.grahambartley.heistcraft.lock;

import java.util.List;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class KeyItem extends Item {

  public static final String OPENS_KEY = "heistcraft.key.tooltip.opens";
  public static final String UNCUT_KEY = "heistcraft.key.tooltip.uncut";

  private final LockMetal metal;

  public KeyItem(final LockMetal metal, final Settings settings) {
    super(settings);
    if (metal == null) {
      throw new IllegalArgumentException("A key needs a metal");
    }
    this.metal = metal;
  }

  public LockMetal metal() {
    return metal;
  }

  public boolean canBeCopied() {
    return true;
  }

  @Override
  public void appendTooltip(
      final ItemStack stack,
      final TooltipContext context,
      final List<Text> lines,
      final TooltipType type) {
    lines.add(
        LockIdentity.of(stack)
            .map(id -> Text.translatable(OPENS_KEY, LockLabel.shortIdOf(id)))
            .orElseGet(() -> Text.translatable(UNCUT_KEY))
            .formatted(Formatting.GRAY));
  }
}
