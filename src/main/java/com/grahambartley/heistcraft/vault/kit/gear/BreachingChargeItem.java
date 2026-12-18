package com.grahambartley.heistcraft.vault.kit.gear;

import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.sound.SoundPlayer;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemUsageContext;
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
    if (player != null && !world.canPlayerModifyAt(player, context.getBlockPos())) {
      return ActionResult.PASS;
    }
    if (!world.getBlockState(context.getBlockPos()).isIn(GearTags.WEAK_WALLS)) {
      if (!world.isClient && player != null) {
        player.sendMessage(Text.translatable("heistcraft.breaching_charge.not_weak"), true);
      }
      return ActionResult.FAIL;
    }
    if (!world.isClient) {
      world.spawnEntity(
          BreachingChargeEntity.placedOn(world, context.getBlockPos(), context.getSide(), player));
      SoundPlayer.shared()
          .atBlock(
              world,
              context.getBlockPos(),
              SoundCue.block(SoundEvents.ENTITY_TNT_PRIMED, 1.0f, 1.0f));
      context.getStack().decrementUnlessCreative(1, player);
    }
    return ActionResult.success(world.isClient);
  }
}
