package com.grahambartley.heistcraft.vault.relic;

import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.lock.LockUseEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;

public final class SkeletonKeyItem extends Item implements SealedDoorTool {

  private static final String DISABLED_KEY = "heistcraft.skeleton_key.disabled";
  private static final String TOO_HARD_KEY = "heistcraft.skeleton_key.netherite";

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
    final SealedDoorKeys.Turn turn =
        SealedDoorKeys.turn(
            world, anchor, player, held, metal -> metal != LockMetal.NETHERITE, TOO_HARD_KEY);
    if (turn == SealedDoorKeys.Turn.OPENED) {
      LockUseEvents.FORCED.invoker().onOpened(world, anchor, player);
    }
    return turn.result();
  }
}
