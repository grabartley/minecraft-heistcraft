package com.grahambartley.heistcraft.explosive;

import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.heat.HeatSource;
import com.grahambartley.heistcraft.vault.heat.VaultHeat;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import net.minecraft.entity.Entity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

public final class Blasts {

  public static final float FRAG_POWER = 2.5f;
  public static final float STICKY_BOMB_POWER = 3.0f;

  private Blasts() {}

  public static void explode(
      final ServerWorld world,
      final Entity source,
      @Nullable final Entity owner,
      final Vec3d at,
      final float power) {
    world.createExplosion(
        source,
        world.getDamageSources().explosion(source, owner),
        new ExplosiveBlockRule(VaultSites.of(world), ServerConfigHolder.current().guns()),
        at.x,
        at.y,
        at.z,
        power,
        false,
        World.ExplosionSourceType.TNT);
    raiseAlarm(world, at);
  }

  public static void raiseAlarm(final ServerWorld world, final Vec3d at) {
    VaultHeat.raiseToBandAt(world, BlockPos.ofFloored(at), HeatBand.ALARM, HeatSource.EXPLOSIVE);
  }
}
