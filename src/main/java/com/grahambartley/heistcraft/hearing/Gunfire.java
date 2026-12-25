package com.grahambartley.heistcraft.hearing;

import com.grahambartley.heistcraft.awareness.HeistWatchers;
import com.grahambartley.heistcraft.hearing.Earshot.Listener;
import com.grahambartley.heistcraft.stun.Stuns;
import com.grahambartley.heistcraft.vault.enemy.CountingOrderEntity;
import com.grahambartley.heistcraft.vault.heat.ShotNoise;
import com.grahambartley.heistcraft.vault.heat.VaultSculkEars;
import com.grahambartley.heistcraft.vault.result.HeistRecorder;
import com.grahambartley.heistcraft.vault.seal.VaultWards;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import com.grahambartley.shared.awareness.api.SightRange;
import com.grahambartley.shared.guns.api.GunEvents;
import com.grahambartley.shared.guns.api.GunInfo;
import com.grahambartley.shared.guns.api.GunStat;
import java.util.List;
import java.util.stream.DoubleStream;
import java.util.stream.Stream;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class Gunfire {

  private static final double PLACED_WITHOUT_FLASH_WITHIN = SightRange.FULL;
  private static final OncePerTick<Hearers> SEARCHES = new OncePerTick<>();

  private Gunfire() {}

  public static void register() {
    GunEvents.FIRED.register(Gunfire::fired);
    ServerTickEvents.END_SERVER_TICK.register(server -> SEARCHES.clear());
  }

  private static void fired(final GunEvents.Shot shot) {
    final LivingEntity shooter = shot.shooter();
    if (!(shooter.getWorld() instanceof ServerWorld world)
        || VaultWards.isExempt(shooter)
        || shot.stats().flag(GunStat.SUPPRESSED)) {
      return;
    }
    if (shooter instanceof ServerPlayerEntity player
        && VaultSites.of(world).activeAt(player.getBlockPos()).isPresent()) {
      HeistRecorder.firedLoud(player);
    }
    final double heardAt = shot.heardAt();
    final Hearers hearers =
        SEARCHES.get(
            shooter.getUuid(),
            world.getServer().getTicks(),
            known -> known.reach() >= heardAt,
            () -> search(world, shooter, loudest(shooter, heardAt)));
    final HeardNoise heard = HeardNoise.gunshot(shooter.getBlockPos(), world.getTime());
    final boolean flashed = shot.stats().get(GunStat.FLASH) > 0.0;
    ShotReactions.start(
        world,
        hearers.mobs().within(heardAt).stream()
            .filter(mob -> flashed || canPlaceWithoutFlash(mob, shooter))
            .toList(),
        heard);
    ShotNoise.heard(
        world, shot, flashed ? heard : heard.unplaced(), hearers.sites().within(heardAt));
  }

  private static boolean canPlaceWithoutFlash(final MobEntity mob, final LivingEntity shooter) {
    return !(mob instanceof CountingOrderEntity)
        || mob.isInRange(shooter, PLACED_WITHOUT_FLASH_WITHIN)
        || shooter instanceof ServerPlayerEntity player
            && HeistWatchers.sighting(mob, player).isPresent();
  }

  private static double loudest(final LivingEntity shooter, final double heardAt) {
    return DoubleStream.concat(
            DoubleStream.of(heardAt),
            Stream.of(Hand.values())
                .flatMap(hand -> GunInfo.held(shooter, hand).stream())
                .mapToDouble(gun -> Earshot.of(gun.stats())))
        .max()
        .orElse(heardAt);
  }

  private static Hearers search(
      final ServerWorld world, final LivingEntity shooter, final double reach) {
    final Vec3d from = shooter.getPos();
    final List<Listener<MobEntity>> mobs =
        world
            .getEntitiesByClass(
                MobEntity.class,
                Box.of(from, 0.0, 0.0, 0.0).expand(reach),
                mob -> mob != shooter && mob.isAlive() && !Stuns.isOut(mob))
            .stream()
            .map(mob -> new Listener<>(mob, mob.squaredDistanceTo(from)))
            .filter(listener -> Earshot.reaches(listener.squaredDistance(), reach))
            .toList();
    final VaultSites sites = VaultSites.of(world);
    final Stream<Listener<Long>> guarded =
        mobs.stream()
            .filter(listener -> listener.who() instanceof CountingOrderEntity)
            .flatMap(
                listener ->
                    sites.activeAt(listener.who().getBlockPos()).stream()
                        .map(site -> new Listener<>(site.key(), listener.squaredDistance())));
    return new Hearers(
        reach,
        new Earshot<>(mobs),
        new Earshot<>(
            Stream.concat(guarded, VaultSculkEars.listening(world, from, reach)).toList()));
  }

  private record Hearers(double reach, Earshot<MobEntity> mobs, Earshot<Long> sites) {}
}
