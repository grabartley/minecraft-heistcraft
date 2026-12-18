package com.grahambartley.heistcraft.explosive;

import com.grahambartley.heistcraft.stun.Stuns;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.EntityEffectParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public final class ExplosiveClouds {

  public static final int SLEEP_TICKS = 1200;
  public static final int GAS_EFFECT_TICKS = 100;
  public static final int SLOWNESS_IV = 3;
  private static final int PUFF_EVERY = 2;
  private static final double SIGHT_REACH = 32.0;
  private static final int SMOKE_PUFFS = 14;
  private static final int GAS_PUFFS = 10;
  private static final int GAS_COLOUR = 0xFFB8E0A0;
  private static final double SPREAD = ExplosiveCloud.RADIUS / 2.2;

  private static final Map<World, List<ExplosiveCloud>> CLOUDS = new WeakHashMap<>();

  private ExplosiveClouds() {}

  public static void register() {
    ServerTickEvents.END_WORLD_TICK.register(ExplosiveClouds::tick);
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> clear());
  }

  public static synchronized ExplosiveCloud open(
      final ServerWorld world, final ExplosiveCloud.Kind kind, final Vec3d at) {
    final ExplosiveCloud cloud = ExplosiveCloud.opened(kind, at, world.getTime());
    CLOUDS.computeIfAbsent(world, ignored -> new ArrayList<>()).add(cloud);
    return cloud;
  }

  public static synchronized void close(final World world, final ExplosiveCloud cloud) {
    final List<ExplosiveCloud> clouds = CLOUDS.get(world);
    if (clouds != null) {
      clouds.remove(cloud);
    }
  }

  public static synchronized List<ExplosiveCloud> in(final World world) {
    final List<ExplosiveCloud> clouds = CLOUDS.get(world);
    return clouds == null ? List.of() : List.copyOf(clouds);
  }

  public static synchronized void clear() {
    CLOUDS.clear();
  }

  public static boolean hides(final World world, final Vec3d from, final Vec3d to) {
    final List<ExplosiveCloud> clouds;
    synchronized (ExplosiveClouds.class) {
      clouds = CLOUDS.get(world);
      if (clouds == null || clouds.isEmpty()) {
        return false;
      }
      for (final ExplosiveCloud cloud : clouds) {
        if (cloud.hides(from, to)) {
          return true;
        }
      }
    }
    return false;
  }

  private static void tick(final ServerWorld world) {
    final List<ExplosiveCloud> live;
    synchronized (ExplosiveClouds.class) {
      final List<ExplosiveCloud> clouds = CLOUDS.get(world);
      if (clouds == null || clouds.isEmpty()) {
        return;
      }
      clouds.removeIf(cloud -> cloud.expired(world.getTime()));
      live = List.copyOf(clouds);
    }
    for (final ExplosiveCloud cloud : live) {
      if (world.getTime() % PUFF_EVERY == 0) {
        puff(world, cloud);
      }
      for (final LivingEntity inside :
          world.getEntitiesByClass(
              LivingEntity.class,
              cloud.bounds(),
              candidate -> candidate.isAlive() && cloud.holds(candidate.getEyePos()))) {
        affect(cloud.kind(), inside);
      }
      if (cloud.kind() == ExplosiveCloud.Kind.SMOKE) {
        loseSightThrough(world, cloud);
      }
    }
  }

  private static void affect(final ExplosiveCloud.Kind kind, final LivingEntity inside) {
    if (kind != ExplosiveCloud.Kind.SLEEP_GAS) {
      return;
    }
    if (inside instanceof PlayerEntity player) {
      if (!player.isCreative() && !player.isSpectator()) {
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, GAS_EFFECT_TICKS));
        player.addStatusEffect(
            new StatusEffectInstance(StatusEffects.SLOWNESS, GAS_EFFECT_TICKS, SLOWNESS_IV));
      }
    } else if (inside instanceof MobEntity mob && !Stuns.asleep(mob)) {
      Stuns.sleep(mob, SLEEP_TICKS);
    }
  }

  private static void loseSightThrough(final ServerWorld world, final ExplosiveCloud cloud) {
    for (final MobEntity mob :
        world.getEntitiesByClass(
            MobEntity.class,
            cloud.bounds().expand(SIGHT_REACH),
            candidate -> candidate.getTarget() != null)) {
      if (cloud.hides(mob.getEyePos(), mob.getTarget().getEyePos())) {
        mob.setTarget(null);
      }
    }
  }

  private static void puff(final ServerWorld world, final ExplosiveCloud cloud) {
    final boolean smoke = cloud.kind() == ExplosiveCloud.Kind.SMOKE;
    final ParticleEffect particle =
        smoke
            ? ParticleTypes.CAMPFIRE_COSY_SMOKE
            : EntityEffectParticleEffect.create(ParticleTypes.ENTITY_EFFECT, GAS_COLOUR);
    final Vec3d at = cloud.center();
    world.spawnParticles(
        particle,
        at.x,
        at.y,
        at.z,
        smoke ? SMOKE_PUFFS : GAS_PUFFS,
        SPREAD,
        SPREAD / 2.0,
        SPREAD,
        0.0);
    if (smoke) {
      world.spawnParticles(
          ParticleTypes.LARGE_SMOKE,
          at.x,
          at.y,
          at.z,
          SMOKE_PUFFS,
          SPREAD,
          SPREAD / 2.0,
          SPREAD,
          0.0);
    }
  }
}
