package com.grahambartley.heistcraft.lock;

import java.util.List;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.world.World;

public class LockItem extends Item {

  public static final String IDENTIFIED_KEY = "heistcraft.lock.tooltip.identified";
  public static final String UNKEYED_KEY = "heistcraft.lock.tooltip.unkeyed";
  public static final String ALARMED_KEY = "heistcraft.lock.tooltip.alarmed";

  private final LockMetal metal;

  public LockItem(final LockMetal metal, final Settings settings) {
    super(settings);
    if (metal == null) {
      throw new IllegalArgumentException("A lock needs a metal");
    }
    this.metal = metal;
  }

  public LockMetal metal() {
    return metal;
  }

  @Override
  public void onCraft(final ItemStack stack, final World world) {
    if (world == null || world.isClient()) {
      return;
    }
    LockMinting.mint(stack);
  }

  @Override
  public void onCraftByPlayer(final ItemStack stack, final World world, final PlayerEntity player) {
    if (world == null || world.isClient() || player == null) {
      return;
    }
    final boolean unkeyed = LockIdentity.of(stack).isEmpty();
    LockMinting.mint(stack);
    if (unkeyed) {
      MatchingKey.handTo(player, stack);
    }
  }

  @Override
  public void appendTooltip(
      final ItemStack stack,
      final TooltipContext context,
      final List<Text> lines,
      final TooltipType type) {
    lines.add(
        LockIdentity.of(stack)
            .map(id -> Text.translatable(IDENTIFIED_KEY, LockLabel.shortIdOf(id)))
            .orElseGet(() -> Text.translatable(UNKEYED_KEY))
            .formatted(Formatting.GRAY));
    if (LockAlarms.isFitted(stack)) {
      lines.add(Text.translatable(ALARMED_KEY).formatted(Formatting.GOLD));
    }
  }
}
