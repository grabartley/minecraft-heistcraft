package com.grahambartley.heistcraft.stun;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.passive.GhostPassives;
import com.grahambartley.shared.guns.api.GunEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.brain.MemoryModuleType;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

public final class Stuns {

  public static final TagKey<EntityType<?>> BOSSES =
      TagKey.of(RegistryKeys.ENTITY_TYPE, Identifier.of(HeistCraft.MOD_ID, "bosses"));

  private static final int SEDATED_MOB_TICKS = 1200;
  private static final int SEDATED_PLAYER_TICKS = 100;
  private static final int SLOWNESS_IV = 3;
  public static final int SUBDUED_TICKS = 2400;

  private static volatile EntityClock asleepUntil;
  private static volatile EntityClock blindUntil;
  private static volatile EntityClock knockedOutUntil;

  private Stuns() {}

  public static synchronized void register() {
    if (asleepUntil != null) {
      return;
    }
    asleepUntil = EntityClock.register("asleep_until");
    blindUntil = EntityClock.register("blind_until");
    knockedOutUntil = EntityClock.register("knocked_out_until");
    GunEvents.SUBDUED.register(
        (target, source) -> {
          if (target instanceof MobEntity) {
            knockOut(target, source.getAttacker());
          }
        });
  }

  public static boolean sleep(final MobEntity mob, final int ticks) {
    if (isBoss(mob)) {
      return false;
    }
    require(asleepUntil).run(mob, ticks);
    hold(mob);
    if (!mob.getWorld().isClient) {
      StunEvents.SLEPT.invoker().onStunned(mob);
    }
    return true;
  }

  public static void knockOut(final LivingEntity entity, @Nullable final Entity by) {
    if (entity instanceof PlayerEntity player) {
      player.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, SUBDUED_TICKS));
    } else if (entity instanceof MobEntity mob) {
      knockOut(mob, GhostPassives.ticksDown(by, SUBDUED_TICKS));
    }
  }

  public static boolean knockOut(final MobEntity mob, final int ticks) {
    if (isBoss(mob)) {
      return false;
    }
    final boolean already = isKnockedOut(mob);
    require(knockedOutUntil).run(mob, ticks);
    hold(mob);
    if (!already && !mob.getWorld().isClient) {
      StunEvents.KNOCKED_OUT.invoker().onStunned(mob);
    }
    return true;
  }

  public static void sedate(final LivingEntity entity, @Nullable final Entity by) {
    if (entity instanceof PlayerEntity player) {
      player.addStatusEffect(
          new StatusEffectInstance(StatusEffects.BLINDNESS, SEDATED_PLAYER_TICKS));
      player.addStatusEffect(
          new StatusEffectInstance(StatusEffects.SLOWNESS, SEDATED_PLAYER_TICKS, SLOWNESS_IV));
    } else if (entity instanceof MobEntity mob && !isAsleep(mob)) {
      sleep(mob, GhostPassives.ticksDown(by, SEDATED_MOB_TICKS));
    }
  }

  public static boolean isBoss(final Entity entity) {
    return entity.getType().isIn(BOSSES);
  }

  public static void blind(final MobEntity mob, final int ticks) {
    require(blindUntil).run(mob, ticks);
    forgetTarget(mob);
    if (!mob.getWorld().isClient) {
      StunEvents.BLINDED.invoker().onStunned(mob);
    }
  }

  public static boolean isAsleep(final Entity entity) {
    return active(entity, asleepUntil);
  }

  public static boolean isKnockedOut(final Entity entity) {
    return active(entity, knockedOutUntil);
  }

  public static boolean isOut(final Entity entity) {
    return isAsleep(entity) || isKnockedOut(entity);
  }

  public static boolean isBlind(final Entity entity) {
    return active(entity, blindUntil);
  }

  public static long asleepFor(final Entity entity) {
    return left(entity, asleepUntil);
  }

  public static long blindFor(final Entity entity) {
    return left(entity, blindUntil);
  }

  public static long knockedOutFor(final Entity entity) {
    return left(entity, knockedOutUntil);
  }

  public static boolean seesNothing(final Entity entity) {
    return isOut(entity) || isBlind(entity);
  }

  public static void hold(final MobEntity mob) {
    forgetTarget(mob);
    stop(mob);
  }

  public static void stop(final MobEntity mob) {
    mob.getNavigation().stop();
    mob.setJumping(false);
    mob.forwardSpeed = 0.0f;
    mob.sidewaysSpeed = 0.0f;
    mob.upwardSpeed = 0.0f;
    mob.setVelocity(0.0, Math.min(0.0, mob.getVelocity().y), 0.0);
    if (mob instanceof CreeperEntity creeper) {
      creeper.setFuseSpeed(-1);
    }
  }

  public static void forgetTarget(final MobEntity mob) {
    mob.setTarget(null);
    mob.getBrain().forget(MemoryModuleType.ATTACK_TARGET);
  }

  private static boolean active(final Entity entity, final EntityClock clock) {
    return clock != null && clock.running(entity);
  }

  private static long left(final Entity entity, final EntityClock clock) {
    return clock == null ? 0L : clock.left(entity);
  }

  private static <T> T require(final T value) {
    if (value == null) {
      throw new IllegalStateException("Stuns are not registered yet");
    }
    return value;
  }
}
