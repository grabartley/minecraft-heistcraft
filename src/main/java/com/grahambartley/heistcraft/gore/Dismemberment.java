package com.grahambartley.heistcraft.gore;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.explosive.Explosives;
import com.grahambartley.heistcraft.gunsmith.Gunsmithing;
import com.grahambartley.shared.gore.api.Blow;
import com.grahambartley.shared.gore.api.Blows;
import com.grahambartley.shared.gore.api.Bodies;
import com.grahambartley.shared.gore.api.BodyPart;
import com.grahambartley.shared.gore.api.BodyRule;
import com.grahambartley.shared.gore.api.GoreEvents;
import com.grahambartley.shared.gore.api.Spray;
import com.grahambartley.shared.gore.api.Sprays;
import com.grahambartley.shared.guns.api.GunEvents;
import java.util.List;
import java.util.Optional;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;

public final class Dismemberment {

  public static final double SHRAPNEL_LIMB_CHANCE = 0.2;

  private static volatile AttachmentType<GunWound> gunWound;

  private Dismemberment() {}

  public static synchronized void register() {
    if (gunWound != null) {
      return;
    }
    gunWound = AttachmentRegistry.create(Identifier.of(HeistCraft.MOD_ID, "gun_wound"));
    GunEvents.HIT.register(
        (hit, damage) -> {
          hit.bullet().setAttached(gunWound, wound(hit));
          return damage;
        });
    GoreEvents.BLOW.register(
        (victim, source, blow) ->
            allowed(victim) ? blow : new Blow(blow.severing(), true, blow.shot()));
    GoreEvents.SPRAY.register((victim, source, spray) -> spray.map(shown -> spray(source, shown)));
    ServerLivingEntityEvents.AFTER_DAMAGE.register(
        (victim, source, dealt, taken, blocked) -> {
          if (!blocked && taken > 0.0F) {
            wounded(victim, source);
          }
        });
    ServerLivingEntityEvents.AFTER_DEATH.register(Dismemberment::killed);
  }

  private static GunWound wound(final GunEvents.Hit hit) {
    return GunWound.of(
        Gunsmithing.firearmOf(hit.gun().getItem()).orElse(null),
        Gunsmithing.roundOf(hit.round().getItem()).orElse(null),
        hit.shooter().getEyePos().distanceTo(hit.at()),
        hit.pellets());
  }

  private static Optional<GunWound> woundOf(final DamageSource source) {
    return Optional.ofNullable(source.getSource()).map(direct -> direct.getAttached(gunWound));
  }

  private static Spray spray(final DamageSource source, final Spray shown) {
    return shown.equals(Spray.SHOT) && woundOf(source).filter(GunWound::scattered).isPresent()
        ? Spray.SCATTER
        : shown;
  }

  private static void wounded(final LivingEntity victim, final DamageSource source) {
    if (source.isOf(Explosives.SHRAPNEL)) {
      final List<BodyPart> limbs = BodyPart.limbs();
      sever(
          victim,
          source,
          SHRAPNEL_LIMB_CHANCE,
          Optional.of(Util.getRandom(limbs, victim.getRandom())));
      return;
    }
    woundOf(source)
        .ifPresent(
            wound ->
                sever(
                    victim,
                    source,
                    wound.limbChance(),
                    Blows.aimed(victim, source).filter(BodyPart::limb)));
  }

  private static void killed(final LivingEntity victim, final DamageSource source) {
    woundOf(source)
        .ifPresent(
            wound ->
                sever(
                    victim,
                    source,
                    wound.headChance(),
                    Blows.aimed(victim, source).filter(BodyPart.HEAD::equals)));
  }

  private static void sever(
      final LivingEntity victim,
      final DamageSource source,
      final double chance,
      final Optional<BodyPart> aimed) {
    aimed
        .filter(part -> !Bodies.missing(victim, part))
        .filter(part -> allowed(victim) && Blows.mayTakePart(victim, source))
        .filter(part -> rolls(victim, chance))
        .ifPresent(part -> Bodies.sever(victim, part, Sprays.yaw(victim, source)));
  }

  private static boolean allowed(final LivingEntity victim) {
    return ServerConfigHolder.current().gore().allowsLostParts(victim instanceof PlayerEntity);
  }

  private static boolean rolls(final LivingEntity victim, final double chance) {
    final BodyRule rule = BodyRule.of(victim);
    return (!rule.onlyWhenStaggered() || GoreEvents.STAGGERED.invoker().test(victim))
        && victim.getRandom().nextDouble() < chance * rule.chanceScale();
  }
}
