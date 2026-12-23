package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.lock.LockBreakers;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.world.World;
import net.minecraft.world.explosion.Explosion;
import net.minecraft.world.explosion.ExplosionBehavior;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerWorld.class)
public class BlastBreakerMixin {

  @Inject(method = "createExplosion", at = @At("HEAD"))
  private void heistCraft$nameTheBreaker(
      final Entity entity,
      final DamageSource damageSource,
      final ExplosionBehavior behavior,
      final double x,
      final double y,
      final double z,
      final float power,
      final boolean createFire,
      final World.ExplosionSourceType sourceType,
      final ParticleEffect particle,
      final ParticleEffect emitterParticle,
      final RegistryEntry<SoundEvent> soundEvent,
      final CallbackInfoReturnable<Explosion> info) {
    final ServerWorld world = (ServerWorld) (Object) this;
    final DamageSource blast =
        damageSource == null ? Explosion.createDamageSource(world, entity) : damageSource;
    LockBreakers.blastStarts(world, blast.getAttacker());
  }

  @Inject(method = "createExplosion", at = @At("RETURN"))
  private void heistCraft$forgetTheBreaker(
      final Entity entity,
      final DamageSource damageSource,
      final ExplosionBehavior behavior,
      final double x,
      final double y,
      final double z,
      final float power,
      final boolean createFire,
      final World.ExplosionSourceType sourceType,
      final ParticleEffect particle,
      final ParticleEffect emitterParticle,
      final RegistryEntry<SoundEvent> soundEvent,
      final CallbackInfoReturnable<Explosion> info) {
    LockBreakers.blastFinishes();
  }
}
