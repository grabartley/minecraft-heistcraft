package com.grahambartley.heistcraft.awareness;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.awareness.CrimeLog.Act;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.explosive.ExplosiveClouds;
import com.grahambartley.heistcraft.stun.StunEvents;
import com.grahambartley.heistcraft.stun.Stuns;
import com.grahambartley.heistcraft.vault.enemy.BailiffEntity;
import com.grahambartley.heistcraft.vault.enemy.CountingOrderEntity;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.shared.awareness.api.AwarenessChannel;
import com.grahambartley.shared.awareness.api.AwarenessEvents;
import com.grahambartley.shared.awareness.api.FallRule;
import com.grahambartley.shared.awareness.api.Gaze;
import com.grahambartley.shared.awareness.api.SightRange;
import com.grahambartley.shared.awareness.api.Sighting;
import com.grahambartley.shared.awareness.api.ViewCone;
import com.grahambartley.shared.awareness.api.Watcher;
import com.grahambartley.shared.awareness.api.WatcherSight;
import java.util.List;
import java.util.Optional;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

public final class HeistWatchers {

  public static final TagKey<Block> SEE_THROUGH =
      TagKey.of(RegistryKeys.BLOCK, Identifier.of(HeistCraft.MOD_ID, "see_through"));

  private static final int QUIET_TICKS = 40;
  private static final double FALL_PER_SECOND = 10.0;

  public static final AwarenessChannel CHANNEL =
      AwarenessChannel.builder(
              Identifier.of(HeistCraft.MOD_ID, "watchers"),
              FallRule.of(QUIET_TICKS, FALL_PER_SECOND))
          .seeThrough(SEE_THROUGH)
          .blocksSight(ExplosiveClouds::hides)
          .indicators(server -> ServerConfigHolder.current().heists().awarenessIndicators())
          .register();

  private HeistWatchers() {}

  public static void register() {
    AwarenessScan.register();
    Provocations.register();
    GunBeams.register();
    StunEvents.SLEPT.register(HeistWatchers::forget);
    StunEvents.KNOCKED_OUT.register(HeistWatchers::forget);
    StunEvents.BLINDED.register(HeistWatchers::blinded);
    AwarenessEvents.WATCHER_REMOVED.register(CrimeLog.shared()::forget);
  }

  public static void committed(
      final ServerPlayerEntity player, final VaultSite site, final Crime crime) {
    CrimeLog.shared()
        .commit(
            player.getUuid(),
            new Act(
                crime,
                Optional.of(site.key()),
                player.getServer().getTicks(),
                HeistMasks.hides(player)));
  }

  public static void stoleFrom(final ServerPlayerEntity player, final BlockPos chest) {
    CrimeLog.shared()
        .commit(
            player.getUuid(),
            Act.theftFrom(chest, player.getServer().getTicks(), HeistMasks.hides(player)));
  }

  public static double highestOf(
      final List<? extends LivingEntity> watchers, final ServerPlayerEntity player) {
    return CHANNEL.highest(watchers.stream().map(Watcher::of).toList(), player);
  }

  public static boolean isWatcher(final Entity entity) {
    return Onlookers.ORDER.include(entity);
  }

  public static boolean canWatch(final Entity entity) {
    return Onlookers.ORDER.canInclude(entity);
  }

  static double rangeOf(
      final LivingEntity watcher, final ServerPlayerEntity player, final double visibleWithin) {
    final double base =
        watcher instanceof CountingOrderEntity guard ? GuardSight.rangeOf(guard) : SightRange.FULL;
    return GuardSight.rangeTo(base, player, visibleWithin);
  }

  public static Optional<Sighting> sighting(
      final LivingEntity watcher, final ServerPlayerEntity player) {
    return sighting(watcher, player, GuardSight.visibleWithin(player));
  }

  static Optional<Sighting> sighting(
      final LivingEntity watcher, final ServerPlayerEntity player, final double visibleWithin) {
    if (Stuns.seesNothing(watcher) || !notices(watcher, player)) {
      return Optional.empty();
    }
    return WatcherSight.player(
        CHANNEL, Gaze.of(watcher), ViewCone.EYES, player, rangeOf(watcher, player, visibleWithin));
  }

  public static boolean notices(final LivingEntity watcher, final ServerPlayerEntity player) {
    return !(watcher instanceof BailiffEntity bailiff) || bailiff.inHisVault(player);
  }

  public static List<LivingEntity> near(final ServerWorld world, final ServerPlayerEntity player) {
    return near(world, player, Onlookers.ORDER);
  }

  public static List<LivingEntity> near(
      final ServerWorld world, final ServerPlayerEntity player, final Onlookers who) {
    return world.getEntitiesByClass(
        LivingEntity.class,
        Box.of(player.getEyePos(), 2 * SightRange.FULL, 2 * SightRange.FULL, 2 * SightRange.FULL),
        who::include);
  }

  public static boolean alertedTo(final LivingEntity watcher, final ServerPlayerEntity player) {
    return CHANNEL.value(Watcher.of(watcher), player) >= AwarenessChannel.MAX;
  }

  public static void alert(final LivingEntity watcher, final ServerPlayerEntity player) {
    CHANNEL.alert(Watcher.of(watcher), player);
  }

  public static void alertThoseWhoSee(final ServerWorld world, final ServerPlayerEntity player) {
    final double visibleWithin = GuardSight.visibleWithin(player);
    for (final LivingEntity watcher : near(world, player)) {
      sighting(watcher, player, visibleWithin)
          .ifPresent(
              seen -> {
                alert(watcher, player);
                CHANNEL.saw(Watcher.of(watcher), player, seen.at());
              });
    }
  }

  public static boolean isSeen(final ServerWorld world, final ServerPlayerEntity player) {
    final double visibleWithin = GuardSight.visibleWithin(player);
    return near(world, player).stream()
        .anyMatch(watcher -> sighting(watcher, player, visibleWithin).isPresent());
  }

  public static void forget(final Entity watcher) {
    CHANNEL.clear(Watcher.of(watcher));
  }

  public static void blinded(final Entity watcher) {
    CHANNEL.forgetUnalerted(Watcher.of(watcher));
  }
}
