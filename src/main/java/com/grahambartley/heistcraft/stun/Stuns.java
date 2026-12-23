package com.grahambartley.heistcraft.stun;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.shared.guns.api.GunEvents;
import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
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

public final class Stuns {

  public static final TagKey<EntityType<?>> BOSSES =
      TagKey.of(RegistryKeys.ENTITY_TYPE, Identifier.of(HeistCraft.MOD_ID, "bosses"));

  private static final int SEDATED_MOB_TICKS = 1200;
  private static final int SEDATED_PLAYER_TICKS = 100;
  private static final int SLOWNESS_IV = 3;
  public static final int SUBDUED_TICKS = 2400;

  private static volatile AttachmentType<Long> asleepUntil;
  private static volatile AttachmentType<Long> blindUntil;
  private static volatile AttachmentType<Long> knockedOutUntil;

  private Stuns() {}

  public static synchronized void register() {
    if (asleepUntil != null) {
      return;
    }
    asleepUntil = clock("asleep_until");
    blindUntil = clock("blind_until");
    knockedOutUntil = clock("knocked_out_until");
    GunEvents.SUBDUED.register(
        (target, source) -> {
          if (target instanceof MobEntity) {
            knockOut(target);
          }
        });
  }

  public static boolean sleep(final MobEntity mob, final int ticks) {
    if (isBoss(mob)) {
      return false;
    }
    stamp(mob, require(asleepUntil), ticks);
    hold(mob);
    if (!mob.getWorld().isClient) {
      StunEvents.SLEPT.invoker().onStunned(mob);
    }
    return true;
  }

  public static void knockOut(final LivingEntity entity) {
    if (entity instanceof PlayerEntity player) {
      player.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, SUBDUED_TICKS));
    } else if (entity instanceof MobEntity mob) {
      knockOut(mob, SUBDUED_TICKS);
    }
  }

  public static boolean knockOut(final MobEntity mob, final int ticks) {
    if (isBoss(mob)) {
      return false;
    }
    final boolean already = isKnockedOut(mob);
    stamp(mob, require(knockedOutUntil), ticks);
    hold(mob);
    if (!already && !mob.getWorld().isClient) {
      StunEvents.KNOCKED_OUT.invoker().onStunned(mob);
    }
    return true;
  }

  public static void sedate(final LivingEntity entity) {
    if (entity instanceof PlayerEntity player) {
      player.addStatusEffect(
          new StatusEffectInstance(StatusEffects.BLINDNESS, SEDATED_PLAYER_TICKS));
      player.addStatusEffect(
          new StatusEffectInstance(StatusEffects.SLOWNESS, SEDATED_PLAYER_TICKS, SLOWNESS_IV));
    } else if (entity instanceof MobEntity mob && !isAsleep(mob)) {
      sleep(mob, SEDATED_MOB_TICKS);
    }
  }

  public static boolean isBoss(final Entity entity) {
    return entity.getType().isIn(BOSSES);
  }

  public static void blind(final MobEntity mob, final int ticks) {
    stamp(mob, require(blindUntil), ticks);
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
    mob.getNavigation().stop();
    forgetTarget(mob);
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

  private static void stamp(final MobEntity mob, final AttachmentType<Long> type, final int ticks) {
    final long now = mob.getWorld().getTime();
    mob.setAttached(type, StunClock.until(now, ticks, mob.getAttachedOrElse(type, now)));
  }

  private static boolean active(final Entity entity, final AttachmentType<Long> type) {
    if (type == null || !entity.hasAttached(type)) {
      return false;
    }
    final long now = entity.getWorld().getTime();
    if (StunClock.active(now, entity.getAttachedOrElse(type, now))) {
      return true;
    }
    entity.removeAttached(type);
    return false;
  }

  private static long left(final Entity entity, final AttachmentType<Long> type) {
    if (!active(entity, type)) {
      return 0L;
    }
    return entity.getAttachedOrElse(type, 0L) - entity.getWorld().getTime();
  }

  private static AttachmentType<Long> clock(final String name) {
    return AttachmentRegistry.create(
        Identifier.of(HeistCraft.MOD_ID, name), builder -> builder.persistent(Codec.LONG));
  }

  private static <T> T require(final T value) {
    if (value == null) {
      throw new IllegalStateException("Stuns are not registered yet");
    }
    return value;
  }
}
