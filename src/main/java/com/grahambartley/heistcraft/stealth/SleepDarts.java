package com.grahambartley.heistcraft.stealth;

import com.grahambartley.heistcraft.awareness.Provocations;
import com.grahambartley.heistcraft.gunsmith.Gunsmithing;
import com.grahambartley.heistcraft.gunsmith.Round;
import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.sound.SoundPlayer;
import com.grahambartley.heistcraft.sound.StealthSoundEvents;
import com.grahambartley.heistcraft.stun.Stuns;
import com.grahambartley.shared.guns.api.GunEvents;
import com.grahambartley.shared.guns.api.GunShooting;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;

public final class SleepDarts {

  private static final double PRICK = 1.0;
  private static final int HEARD_WITHIN = 8;

  private SleepDarts() {}

  static void register() {
    GunEvents.HIT.register((hit, damage) -> isDart(hit.round()) ? prick(hit.target()) : damage);
    ServerLivingEntityEvents.ALLOW_DAMAGE.register(
        (target, source, amount) -> !isDart(source.getSource()) || !sedates(target, source));
  }

  public static boolean isDart(final Entity projectile) {
    return projectile != null
        && GunShooting.round(projectile).filter(SleepDarts::isDart).isPresent();
  }

  static boolean isDart(final ItemStack round) {
    return Gunsmithing.roundOf(round.getItem()).filter(Round.SLEEP_DART::equals).isPresent();
  }

  private static double prick(final Entity target) {
    return StealthTargets.creature(target) && !Stuns.isBoss(target) ? PRICK : 0.0;
  }

  private static boolean sedates(final LivingEntity target, final DamageSource source) {
    if (Stuns.isBoss(target) || target.blockedByShield(source)) {
      return false;
    }
    if (source.getAttacker() instanceof ServerPlayerEntity shooter) {
      Provocations.struck(shooter, target);
    }
    Stuns.sedate(target);
    SoundPlayer.shared()
        .at(
            target.getWorld(),
            target.getEyePos(),
            SoundCue.player(StealthSoundEvents.SLEEP_DART_HIT, 0.6f, 1.0f).reaching(HEARD_WITHIN));
    return true;
  }
}
