package com.grahambartley.heistcraft.fence;

import com.grahambartley.heistcraft.vault.enemy.BellringerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;

public final class ManaclesItem extends Item {

  private static final int HELD_TICKS = 200;
  private static final int HELD_FAST = 5;

  public ManaclesItem(final Settings settings) {
    super(settings);
  }

  @Override
  public ActionResult useOnEntity(
      final ItemStack stack, final PlayerEntity user, final LivingEntity target, final Hand hand) {
    if (!(target instanceof BellringerEntity)) {
      return ActionResult.PASS;
    }
    if (!user.getWorld().isClient()) {
      target.addStatusEffect(
          new StatusEffectInstance(StatusEffects.SLOWNESS, HELD_TICKS, HELD_FAST));
      target.playSound(SoundEvents.ITEM_ARMOR_EQUIP_CHAIN.value(), 1.0f, 0.8f);
      stack.decrementUnlessCreative(1, user);
    }
    return ActionResult.SUCCESS;
  }
}
