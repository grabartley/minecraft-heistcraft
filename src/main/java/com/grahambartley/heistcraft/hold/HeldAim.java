package com.grahambartley.heistcraft.hold;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

public final class HeldAim {

  private static final double REACH = 4.5;

  private HeldAim() {}

  public static boolean isOn(final LivingEntity user, final BlockPos pos) {
    final double reach =
        user instanceof PlayerEntity player ? player.getBlockInteractionRange() : REACH;
    final Vec3d eyes = user.getEyePos();
    final BlockHitResult hit =
        user.getWorld()
            .raycast(
                new RaycastContext(
                    eyes,
                    eyes.add(user.getRotationVector().multiply(reach)),
                    RaycastContext.ShapeType.OUTLINE,
                    RaycastContext.FluidHandling.NONE,
                    user));
    return hit.getType() == HitResult.Type.BLOCK && hit.getBlockPos().equals(pos);
  }
}
