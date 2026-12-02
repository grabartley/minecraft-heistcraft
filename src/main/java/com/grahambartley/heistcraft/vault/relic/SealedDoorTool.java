package com.grahambartley.heistcraft.vault.relic;

import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;

public interface SealedDoorTool {

  ActionResult useOnSealedDoor(
      ServerWorld world,
      BlockPos anchor,
      ServerPlayerEntity player,
      ItemStack held,
      BlockHitResult hit);
}
