package com.grahambartley.heistcraft.vault.kit.gear;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.world.World;

public class BreachingChargeItem extends Item {

  public BreachingChargeItem(final Settings settings) {
    super(settings);
  }

  @Override
  public ActionResult useOnBlock(final ItemUsageContext context) {
    final World world = context.getWorld();
    final PlayerEntity player = context.getPlayer();
    if (!world.getBlockState(context.getBlockPos()).isIn(GearTags.WEAK_WALLS)) {
      if (!world.isClient && player != null) {
        player.sendMessage(Text.translatable("heistcraft.breaching_charge.not_weak"), true);
      }
      return ActionResult.FAIL;
    }
    if (!world.isClient) {
      world.spawnEntity(
          BreachingChargeEntity.placedOn(world, context.getBlockPos(), context.getSide()));
      world.playSound(
          null,
          context.getBlockPos(),
          SoundEvents.ENTITY_TNT_PRIMED,
          SoundCategory.BLOCKS,
          1.0f,
          1.0f);
      if (player == null || !player.isInCreativeMode()) {
        context.getStack().decrement(1);
      }
    }
    return ActionResult.success(world.isClient);
  }
}
