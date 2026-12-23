package com.grahambartley.heistcraft.explosive;

import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import net.minecraft.entity.Entity;
import net.minecraft.server.world.ServerWorld;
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
        null,
        world.getDamageSources().explosion(source, owner),
        new ExplosiveBlockRule(VaultSites.of(world), ServerConfigHolder.current().guns()),
        at.x,
        at.y,
        at.z,
        power,
        false,
        World.ExplosionSourceType.TNT);
  }
}
