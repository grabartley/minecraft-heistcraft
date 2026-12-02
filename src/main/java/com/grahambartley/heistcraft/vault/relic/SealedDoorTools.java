package com.grahambartley.heistcraft.vault.relic;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.lock.LockAnchor;
import com.grahambartley.heistcraft.vault.seal.SealedDoors;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.world.World;

public final class SealedDoorTools {

  private static final Identifier BEFORE_LOCKS =
      Identifier.of(HeistCraft.MOD_ID, "sealed_door_tools");

  private SealedDoorTools() {}

  public static void register() {
    UseBlockCallback.EVENT.addPhaseOrdering(BEFORE_LOCKS, Event.DEFAULT_PHASE);
    UseBlockCallback.EVENT.register(BEFORE_LOCKS, SealedDoorTools::onUseBlock);
  }

  private static ActionResult onUseBlock(
      final PlayerEntity player, final World world, final Hand hand, final BlockHitResult hit) {
    final ItemStack held = player.getStackInHand(hand);
    if (hand != Hand.MAIN_HAND
        || !(held.getItem() instanceof SealedDoorTool tool)
        || !(world instanceof ServerWorld server)
        || !(player instanceof ServerPlayerEntity user)
        || !SealedDoors.isSealed(world.getBlockState(hit.getBlockPos()))) {
      return ActionResult.PASS;
    }
    return LockAnchor.of(server, hit.getBlockPos())
        .map(anchor -> tool.useOnSealedDoor(server, anchor, user, held, hit))
        .orElse(ActionResult.PASS);
  }
}
