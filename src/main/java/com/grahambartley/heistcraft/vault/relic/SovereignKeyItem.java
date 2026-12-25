package com.grahambartley.heistcraft.vault.relic;

import com.grahambartley.heistcraft.lock.LockMetal;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;

public final class SovereignKeyItem extends Item implements SealedDoorTool {

  private static final String ONLY_NETHERITE_KEY = "heistcraft.sovereign_key.only_netherite";

  public SovereignKeyItem(final Settings settings) {
    super(settings);
  }

  @Override
  public ActionResult useOnSealedDoor(
      final ServerWorld world,
      final BlockPos anchor,
      final ServerPlayerEntity player,
      final ItemStack held,
      final BlockHitResult hit) {
    return SealedDoorKeys.turn(
            world, anchor, player, held, metal -> metal == LockMetal.NETHERITE, ONLY_NETHERITE_KEY)
        .result();
  }
}
