package com.grahambartley.heistcraft.gadget;

import com.grahambartley.heistcraft.gunsmith.EffectRounds;
import com.grahambartley.heistcraft.gunsmith.Round;
import com.grahambartley.heistcraft.plan.GuardMarking;
import com.grahambartley.heistcraft.sound.GadgetSoundEvents;
import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.sound.SoundPlayer;
import com.grahambartley.heistcraft.stealth.StealthTargets;
import com.grahambartley.shared.guns.api.GunEvents;
import com.grahambartley.shared.guns.api.GunShooting;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3f;

public final class PaintPellets {

  private static final DustParticleEffect PAINT =
      new DustParticleEffect(new Vector3f(0.95f, 0.2f, 0.55f), 1.4f);
  private static final int DROPS = 14;
  private static final double SPLASH = 0.2;
  private static final int HEARD_WITHIN = 8;

  private PaintPellets() {}

  static void register() {
    EffectRounds.add(Round.PAINT_PELLET, StealthTargets::creature, PaintPellets::splat);
  }

  private static void splat(final LivingEntity target, final DamageSource source) {
    if (!(target.getWorld() instanceof ServerWorld world)) {
      return;
    }
    if (source.getAttacker() instanceof ServerPlayerEntity shooter) {
      GuardMarking.mark(world, shooter, target);
    }
    final Vec3d at = GunShooting.hit(source).map(GunEvents.Hit::at).orElseGet(target::getEyePos);
    world.spawnParticles(PAINT, at.x, at.y, at.z, DROPS, SPLASH, SPLASH, SPLASH, 0.0);
    SoundPlayer.shared()
        .at(
            world,
            at,
            SoundCue.player(GadgetSoundEvents.PAINT_SPLAT, 0.8f, 1.0f).reaching(HEARD_WITHIN));
  }
}
