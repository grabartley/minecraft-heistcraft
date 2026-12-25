package com.grahambartley.heistcraft.explosive;

import com.grahambartley.heistcraft.hearing.RainCover;
import com.grahambartley.heistcraft.sight.Sight;
import com.grahambartley.heistcraft.sound.ExplosiveSoundEvents;
import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.sound.SoundPlayer;
import com.grahambartley.heistcraft.stun.Stuns;
import com.grahambartley.heistcraft.thrown.ThrownPropEntity;
import com.grahambartley.heistcraft.vault.heat.BlastNoise;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import org.jetbrains.annotations.Nullable;

public final class GrenadeBursts {

  public static final double SHRAPNEL_RADIUS = 5.0;
  public static final float SHRAPNEL_DAMAGE = 4.0f;
  private static final int LOUD_RADIUS = 48;
  private static final int CLOUD_SOUND_RADIUS = 16;
  private static final double CLOUD_LIFT = 1.0;

  private GrenadeBursts() {}

  public static Optional<ExplosiveCloud> burst(
      final Grenade grenade,
      final ServerWorld world,
      final Vec3d at,
      final Entity source,
      @Nullable final Entity owner) {
    return switch (grenade) {
      case FRAG -> {
        frag(world, at, source, owner);
        yield Optional.empty();
      }
      case FLASHBANG -> {
        flash(world, at, source, owner);
        yield Optional.empty();
      }
      case SMOKE ->
          Optional.of(
              cloud(
                  world,
                  at,
                  ExplosiveCloud.Kind.SMOKE,
                  ExplosiveSoundEvents.SMOKE_BURST,
                  ThrownPropEntity.throwerOf(source, owner)));
      case SLEEP_GAS ->
          Optional.of(
              cloud(
                  world,
                  at,
                  ExplosiveCloud.Kind.SLEEP_GAS,
                  ExplosiveSoundEvents.SLEEP_GAS_BURST,
                  ThrownPropEntity.throwerOf(source, owner)));
    };
  }

  private static void frag(
      final ServerWorld world, final Vec3d at, final Entity source, @Nullable final Entity owner) {
    Blasts.explode(world, source, owner, at, Blasts.FRAG_POWER);
    shrapnel(world, at, source, owner);
  }

  public static void shrapnel(
      final ServerWorld world, final Vec3d at, final Entity source, @Nullable final Entity owner) {
    for (final LivingEntity struck :
        world.getEntitiesByClass(
            LivingEntity.class,
            new Box(at, at).expand(SHRAPNEL_RADIUS),
            candidate ->
                candidate.isAlive()
                    && !candidate.isSpectator()
                    && candidate.getBoundingBox().getCenter().isInRange(at, SHRAPNEL_RADIUS)
                    && clear(world, at, candidate.getBoundingBox().getCenter(), source))) {
      landEvenJustAfterTheBlast(struck);
      struck.damage(
          world.getDamageSources().create(Explosives.SHRAPNEL, source, owner), SHRAPNEL_DAMAGE);
    }
  }

  private static void landEvenJustAfterTheBlast(final LivingEntity struck) {
    struck.timeUntilRegen = 0;
  }

  private static void flash(
      final ServerWorld world, final Vec3d at, final Entity source, @Nullable final Entity owner) {
    world.spawnParticles(ParticleTypes.FLASH, at.x, at.y, at.z, 1, 0.0, 0.0, 0.0, 0.0);
    world.spawnParticles(ParticleTypes.EXPLOSION, at.x, at.y, at.z, 1, 0.0, 0.0, 0.0, 0.0);
    play(world, at, ExplosiveSoundEvents.FLASHBANG_BURST, LOUD_RADIUS);
    BlastNoise.burst(world, at, source, owner);
    final UUID thrower = ThrownPropEntity.throwerOf(source, owner).orElse(null);
    for (final LivingEntity seen :
        world.getEntitiesByClass(
            LivingEntity.class,
            new Box(at, at).expand(FlashRules.RADIUS),
            candidate ->
                candidate.isAlive()
                    && FlashRules.reaches(candidate.getEyePos(), at)
                    && Sight.clear(world, candidate.getEyePos(), at))) {
      if (seen instanceof PlayerEntity player) {
        if (GrenadeTargets.affects(world, thrower, player)
            && FlashRules.faces(player.getHeadYaw(), player.getPitch(), player.getEyePos(), at)) {
          player.addStatusEffect(
              new StatusEffectInstance(StatusEffects.BLINDNESS, FlashRules.BLIND_TICKS));
          player.addStatusEffect(
              new StatusEffectInstance(StatusEffects.NAUSEA, FlashRules.BLIND_TICKS));
        }
      } else if (seen instanceof MobEntity mob) {
        Stuns.blind(mob, FlashRules.BLIND_TICKS);
      }
    }
  }

  private static ExplosiveCloud cloud(
      final ServerWorld world,
      final Vec3d at,
      final ExplosiveCloud.Kind kind,
      final SoundEvent sound,
      final Optional<UUID> thrower) {
    final ExplosiveCloud cloud =
        ExplosiveClouds.open(world, kind, at.add(0.0, CLOUD_LIFT, 0.0), thrower.orElse(null));
    play(world, at, sound, CLOUD_SOUND_RADIUS);
    return cloud;
  }

  private static boolean clear(
      final ServerWorld world, final Vec3d from, final Vec3d to, final Entity looker) {
    return world
            .raycast(
                new RaycastContext(
                    from,
                    to,
                    RaycastContext.ShapeType.COLLIDER,
                    RaycastContext.FluidHandling.NONE,
                    looker))
            .getType()
        == HitResult.Type.MISS;
  }

  private static void play(
      final ServerWorld world, final Vec3d at, final SoundEvent sound, final int radius) {
    final int reach = (int) RainCover.heardAt(world, BlockPos.ofFloored(at), radius);
    SoundPlayer.shared().at(world, at, SoundCue.player(sound, 1.0f, 1.0f).reaching(reach));
  }
}
