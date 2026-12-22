package com.grahambartley.heistcraft.gore;

import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.explosive.Explosives;
import com.grahambartley.heistcraft.gunsmith.Gunsmithing;
import com.grahambartley.shared.gore.api.Blows;
import com.grahambartley.shared.gore.api.BodyPart;
import com.grahambartley.shared.gore.api.GoreEvents;
import com.grahambartley.shared.gore.api.Spray;
import com.grahambartley.shared.guns.api.GunEvents;
import com.grahambartley.shared.guns.api.GunShooting;
import java.util.Optional;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;

public final class Dismemberment {

  public static final double SHRAPNEL_LIMB_CHANCE = 0.2;

  private static boolean registered;

  private Dismemberment() {}

  public static synchronized void register() {
    if (registered) {
      return;
    }
    registered = true;
    GoreEvents.MAY_LOSE_PART.register(
        victim ->
            ServerConfigHolder.current().gore().allowsLostParts(victim instanceof PlayerEntity));
    GoreEvents.SPRAY.register((victim, source, spray) -> spray.map(shown -> spray(source, shown)));
    ServerLivingEntityEvents.AFTER_DAMAGE.register(
        (victim, source, dealt, taken, blocked) -> {
          if (!blocked && taken > 0.0F) {
            wounded(victim, source);
          }
        });
    ServerLivingEntityEvents.AFTER_DEATH.register(Dismemberment::killed);
  }

  private static Optional<GunWound> woundOf(final DamageSource source) {
    return GunShooting.hit(source).map(Dismemberment::wound);
  }

  private static GunWound wound(final GunEvents.Hit hit) {
    return GunWound.of(
        Gunsmithing.firearmOf(hit.gun().getItem()).orElse(null),
        Gunsmithing.roundOf(hit.round().getItem()).orElse(null),
        hit.shooter().getEyePos().distanceTo(hit.at()),
        hit.pellets(),
        hit.limbChance());
  }

  private static Spray spray(final DamageSource source, final Spray shown) {
    return shown.equals(Spray.SHOT) && woundOf(source).filter(GunWound::scattered).isPresent()
        ? Spray.SCATTER
        : shown;
  }

  private static void wounded(final LivingEntity victim, final DamageSource source) {
    if (source.isOf(Explosives.SHRAPNEL)) {
      cutLimb(victim, source, SHRAPNEL_LIMB_CHANCE);
      return;
    }
    woundOf(source).ifPresent(wound -> cutLimb(victim, source, wound.limbChance()));
  }

  private static void cutLimb(
      final LivingEntity victim, final DamageSource source, final double chance) {
    Blows.aimed(victim, source)
        .filter(BodyPart::limb)
        .ifPresent(limb -> Blows.cut(victim, source, limb, chance));
  }

  private static void killed(final LivingEntity victim, final DamageSource source) {
    woundOf(source)
        .ifPresent(
            wound ->
                Blows.aimed(victim, source)
                    .filter(BodyPart.HEAD::equals)
                    .ifPresent(head -> Blows.cut(victim, source, head, wound.headChance())));
  }
}
