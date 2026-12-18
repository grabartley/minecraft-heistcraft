package com.grahambartley.heistcraft.explosive;

import java.util.List;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class StickyBombItem extends HeldThrowItem {

  public static final String LINKED_KEY = "item.heistcraft.sticky_bomb.linked";
  public static final String UNLINKED_KEY = "item.heistcraft.sticky_bomb.unlinked";

  public StickyBombItem(final Settings settings) {
    super(settings);
  }

  @Override
  protected ThrownItemEntity thrown(
      final ServerWorld world, final LivingEntity user, final ItemStack one, final int heldTicks) {
    return StickyBombEntity.thrown(world, user, one);
  }

  @Override
  public void appendTooltip(
      final ItemStack stack,
      final TooltipContext context,
      final List<Text> tooltip,
      final TooltipType type) {
    tooltip.add(
        Text.translatable(stack.contains(Explosives.linkedDetonator()) ? LINKED_KEY : UNLINKED_KEY)
            .formatted(Formatting.GRAY));
  }
}
