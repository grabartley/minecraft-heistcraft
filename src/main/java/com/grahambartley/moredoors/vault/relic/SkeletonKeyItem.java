package com.grahambartley.moredoors.vault.relic;

import com.grahambartley.moredoors.config.ServerConfigHolder;
import com.grahambartley.moredoors.lock.LockMetal;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;

public final class SkeletonKeyItem extends Item implements SealedDoorTool {

  private static final String DISABLED_KEY = "more-doors.skeleton_key.disabled";
  private static final String TOO_HARD_KEY = "more-doors.skeleton_key.netherite";

  public SkeletonKeyItem(final Settings settings) {
    super(settings);
  }

  @Override
  public ActionResult useOnSealedDoor(
      final ServerWorld world,
      final BlockPos anchor,
      final ServerPlayerEntity player,
      final ItemStack held,
      final BlockHitResult hit) {
    if (!ServerConfigHolder.current().vaults().skeletonKeyEnabled()) {
      player.sendMessage(Text.translatable(DISABLED_KEY), true);
      return ActionResult.SUCCESS;
    }
    return SealedDoorKeys.open(
        world, anchor, player, held, metal -> metal != LockMetal.NETHERITE, TOO_HARD_KEY);
  }
}
