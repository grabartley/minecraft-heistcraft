package com.grahambartley.moredoors.client.camouflage;

import com.grahambartley.moredoors.camouflage.CamouflagePickDecision;
import com.grahambartley.moredoors.client.lock.ClientDoorLocks;
import com.grahambartley.moredoors.config.MoreDoorsConfig;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.world.World;

public final class ClientCamouflagePick implements UseBlockCallback {

  private final ClientDoorLocks locks;
  private final Supplier<MoreDoorsConfig> config;

  public ClientCamouflagePick(final ClientDoorLocks locks, final Supplier<MoreDoorsConfig> config) {
    this.locks = locks;
    this.config = config;
  }

  @Override
  public ActionResult interact(
      final PlayerEntity player, final World world, final Hand hand, final BlockHitResult hit) {
    if (!world.isClient()) {
      return ActionResult.PASS;
    }
    return CamouflagePickDecision.lookFor(
                world.getBlockState(hit.getBlockPos()),
                player,
                player.getStackInHand(hand),
                config.get(),
                locks.guarding(hit.getBlockPos()))
            .isPresent()
        ? ActionResult.SUCCESS
        : ActionResult.PASS;
  }
}
