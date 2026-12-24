package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.vault.heat.BlastNoise;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.explosion.Explosion;
import net.minecraft.world.explosion.ExplosionBehavior;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerWorld.class)
public class BlastNoiseMixin {

  @Inject(method = "createExplosion", at = @At("RETURN"))
  private void heistCraft$raiseTheAlarm(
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
    if (sourceType != World.ExplosionSourceType.TRIGGER) {
      final ServerWorld world = (ServerWorld) (Object) this;
      final DamageSource source =
          damageSource == null ? Explosion.createDamageSource(world, entity) : damageSource;
      BlastNoise.burst(world, new Vec3d(x, y, z), source.getSource(), source.getAttacker());
    }
  }
}
