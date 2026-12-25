package com.grahambartley.heistcraft.stealth;

import com.grahambartley.heistcraft.awareness.Provocations;
import com.grahambartley.heistcraft.gunsmith.EffectRounds;
import com.grahambartley.heistcraft.gunsmith.Round;
import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.sound.SoundPlayer;
import com.grahambartley.heistcraft.sound.StealthSoundEvents;
import com.grahambartley.heistcraft.stun.Stuns;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.server.network.ServerPlayerEntity;

public final class SleepDarts {

  private static final int HEARD_WITHIN = 8;

  private SleepDarts() {}

  static void register() {
    EffectRounds.add(Round.SLEEP_DART, SleepDarts::pricks, SleepDarts::sedate);
  }

  public static boolean isDart(final Entity projectile) {
    return EffectRounds.isRound(projectile, Round.SLEEP_DART);
  }

  private static boolean pricks(final Entity target) {
    return StealthTargets.creature(target) && !Stuns.isBoss(target);
  }

  private static void sedate(final LivingEntity target, final DamageSource source) {
    if (source.getAttacker() instanceof ServerPlayerEntity shooter) {
      Provocations.struck(shooter, target);
    }
    Stuns.sedate(target, source.getAttacker());
    SoundPlayer.shared()
        .at(
            target.getWorld(),
            target.getEyePos(),
            SoundCue.player(StealthSoundEvents.SLEEP_DART_HIT, 0.6f, 1.0f).reaching(HEARD_WITHIN));
  }
}
