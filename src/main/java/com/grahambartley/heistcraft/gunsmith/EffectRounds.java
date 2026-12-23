package com.grahambartley.heistcraft.gunsmith;

import com.grahambartley.shared.guns.api.GunEvents;
import com.grahambartley.shared.guns.api.GunShooting;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.item.ItemStack;

public final class EffectRounds {

  @FunctionalInterface
  public interface Effect {
    void land(LivingEntity target, DamageSource source);
  }

  private record Loaded(Predicate<Entity> affects, Effect effect) {}

  private static final double TOUCH = 1.0;
  private static final Map<Round, Loaded> EFFECTS = new EnumMap<>(Round.class);

  private EffectRounds() {}

  public static void register() {
    GunEvents.HIT.register(
        (hit, damage) ->
            effectOf(hit.round())
                .map(loaded -> loaded.affects().test(hit.target()) ? TOUCH : 0.0)
                .orElse(damage));
    ServerLivingEntityEvents.ALLOW_DAMAGE.register(
        (target, source, amount) -> !landed(target, source));
  }

  public static void add(final Round round, final Predicate<Entity> affects, final Effect effect) {
    EFFECTS.put(round, new Loaded(affects, effect));
  }

  public static boolean isRound(final Entity projectile, final Round round) {
    return roundOf(projectile).filter(round::equals).isPresent();
  }

  private static boolean landed(final LivingEntity target, final DamageSource source) {
    final Optional<Loaded> loaded = roundOf(source.getSource()).map(EFFECTS::get);
    if (loaded.isEmpty()
        || !loaded.get().affects().test(target)
        || target.blockedByShield(source)) {
      return false;
    }
    loaded.get().effect().land(target, source);
    return true;
  }

  private static Optional<Round> roundOf(final Entity projectile) {
    return projectile == null
        ? Optional.empty()
        : GunShooting.round(projectile).flatMap(round -> Gunsmithing.roundOf(round.getItem()));
  }

  private static Optional<Loaded> effectOf(final ItemStack round) {
    return Gunsmithing.roundOf(round.getItem()).map(EFFECTS::get);
  }
}
