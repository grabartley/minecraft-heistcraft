package com.grahambartley.heistcraft.explosive;

import java.util.List;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public class StickyBombItem extends HeldThrowItem {

  public static final String LINKED_KEY = "item.heistcraft.sticky_bomb.linked";
  public static final String UNLINKED_KEY = "item.heistcraft.sticky_bomb.unlinked";
  public static final String NOT_LINKED_KEY = "heistcraft.sticky_bomb.not_linked";

  public StickyBombItem(final Settings settings) {
    super(settings);
  }

  @Override
  public TypedActionResult<ItemStack> use(
      final World world, final PlayerEntity user, final Hand hand) {
    final ItemStack stack = user.getStackInHand(hand);
    if (user.isSneaking() && user.getStackInHand(other(hand)).isOf(Explosives.detonator())) {
      return TypedActionResult.pass(stack);
    }
    if (!stack.contains(Explosives.linkedDetonator())) {
      if (!world.isClient) {
        user.sendMessage(Text.translatable(NOT_LINKED_KEY), true);
      }
      return TypedActionResult.fail(stack);
    }
    return super.use(world, user, hand);
  }

  private static Hand other(final Hand hand) {
    return hand == Hand.MAIN_HAND ? Hand.OFF_HAND : Hand.MAIN_HAND;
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
