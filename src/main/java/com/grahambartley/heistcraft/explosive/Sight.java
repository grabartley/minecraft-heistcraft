package com.grahambartley.heistcraft.explosive;

import com.grahambartley.heistcraft.plan.SightLine;
import com.grahambartley.heistcraft.stun.Stuns;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public final class Sight {

  private Sight() {}

  public static boolean lost(final LivingEntity looker, final Vec3d target) {
    return Stuns.seesNothing(looker)
        || ExplosiveClouds.hides(looker.getWorld(), looker.getEyePos(), target);
  }

  public static boolean clear(final World world, final Vec3d from, final Vec3d to) {
    return SightLine.cast(world, from, to).getType() == HitResult.Type.MISS
        && !ExplosiveClouds.hides(world, from, to);
  }
}
