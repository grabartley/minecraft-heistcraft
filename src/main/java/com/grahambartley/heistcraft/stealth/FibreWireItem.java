package com.grahambartley.heistcraft.stealth;

import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.UseAction;
import net.minecraft.world.World;

public class FibreWireItem extends Item {

  private static final int HOLD_TICKS = 72000;

  public FibreWireItem(final Settings settings) {
    super(settings);
  }

  @Override
  public UseAction getUseAction(final ItemStack stack) {
    return UseAction.BOW;
  }

  @Override
  public int getMaxUseTime(final ItemStack stack, final LivingEntity user) {
    return HOLD_TICKS;
  }

  @Override
  public void onStoppedUsing(
      final ItemStack stack, final World world, final LivingEntity user, final int ticksLeft) {
    if (user instanceof ServerPlayerEntity attacker) {
      Garrotting.letGo(attacker);
    }
  }
}
