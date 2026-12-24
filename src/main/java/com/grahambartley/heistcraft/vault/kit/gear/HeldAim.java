package com.grahambartley.heistcraft.vault.kit.gear;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;

public final class HeldAim {

  private static final double REACH = 4.5;

  private HeldAim() {}

  public static boolean isOn(final LivingEntity user, final BlockPos pos) {
    final double reach =
        user instanceof PlayerEntity player ? player.getBlockInteractionRange() : REACH;
    final HitResult hit = user.raycast(reach, 0.0f, false);
    return hit instanceof BlockHitResult block
        && hit.getType() == HitResult.Type.BLOCK
        && block.getBlockPos().equals(pos);
  }
}
